package com.motoshop.service.impl;

import com.motoshop.dto.BrandOptionDto;
import com.motoshop.dto.CursorPageDto;
import com.motoshop.dto.PageResultDto;
import com.motoshop.dto.VehicleDetailDto;
import com.motoshop.dto.VehicleFilterDto;
import com.motoshop.dto.VehicleSummaryDto;
import com.motoshop.dto.VehicleVariantDto;
import com.motoshop.exception.ResourceNotFoundException;
import com.motoshop.model.entity.Category;
import com.motoshop.model.entity.Motorbike;
import com.motoshop.model.entity.Scooter;
import com.motoshop.model.entity.Vehicle;
import com.motoshop.model.entity.VehicleVariant;
import com.motoshop.model.enums.VehicleStatus;
import com.motoshop.pattern.structural.composite.CategoryComponent;
import com.motoshop.pattern.structural.composite.CategoryGroup;
import com.motoshop.pattern.structural.composite.CategoryLeaf;
import com.motoshop.repository.BrandRepository;
import com.motoshop.repository.CategoryRepository;
import com.motoshop.repository.VehicleRepository;
import com.motoshop.repository.VehicleVariantRepository;
import com.motoshop.service.VehicleCatalogService;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * RealSubject truy van truc tiep CSDL cho {@link VehicleCatalogService}.
 */
@Service("vehicleCatalogServiceImpl")
@Transactional(readOnly = true)
public class VehicleCatalogServiceImpl implements VehicleCatalogService {

    private final VehicleRepository vehicleRepository;
    private final BrandRepository brandRepository;
    private final CategoryRepository categoryRepository;
    private final VehicleVariantRepository vehicleVariantRepository;

    public VehicleCatalogServiceImpl(VehicleRepository vehicleRepository,
                                     BrandRepository brandRepository,
                                     CategoryRepository categoryRepository,
                                     VehicleVariantRepository vehicleVariantRepository) {
        this.vehicleRepository = vehicleRepository;
        this.brandRepository = brandRepository;
        this.categoryRepository = categoryRepository;
        this.vehicleVariantRepository = vehicleVariantRepository;
    }

    @Override
    public PageResultDto<VehicleSummaryDto> searchVehicles(VehicleFilterDto filter, int page, int size) {
        VehicleFilterDto normalized = (filter == null ? VehicleFilterDto.empty() : filter).normalized();
        int safePage = Math.max(0, page);
        int safeSize = Math.max(1, Math.min(size, 48));

        Set<Long> categoryIds = resolveDescendantCategoryIds(normalized.categoryId());
        Specification<Vehicle> spec = buildSpecification(normalized, categoryIds);

        Page<Vehicle> resultPage = vehicleRepository.findAll(
                spec,
                PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.ASC, "id"))
        );

        List<VehicleSummaryDto> items = resultPage.getContent().stream()
                .map(this::toSummaryDto)
                .toList();

        return new PageResultDto<>(
                items,
                resultPage.getNumber(),
                resultPage.getSize(),
                resultPage.getTotalElements(),
                resultPage.getTotalPages()
        );
    }

    @Override
    public CursorPageDto<VehicleSummaryDto> searchVehiclesCursor(VehicleFilterDto filter, Long cursor, int limit) {
        VehicleFilterDto normalized = (filter == null ? VehicleFilterDto.empty() : filter).normalized();
        int safeLimit = Math.max(1, Math.min(limit, 48));

        Set<Long> categoryIds = resolveDescendantCategoryIds(normalized.categoryId());
        Specification<Vehicle> spec = buildSpecification(normalized, categoryIds);
        if (cursor != null) {
            spec = spec.and((root, query, cb) -> cb.greaterThan(root.get("id"), cursor));
        }

        List<VehicleSummaryDto> fetchedPlusOne = vehicleRepository.findAll(
                        spec,
                        PageRequest.of(0, safeLimit + 1, Sort.by(Sort.Direction.ASC, "id"))
                )
                .getContent()
                .stream()
                .map(this::toSummaryDto)
                .toList();

        return CursorPageDto.of(fetchedPlusOne, safeLimit, VehicleSummaryDto::id);
    }

    @Override
    public VehicleDetailDto getVehicleDetail(Long id) {
        Vehicle vehicle = vehicleRepository.findWithDetailsById(id)
                .filter(v -> v.getStatus() == VehicleStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy mẫu xe có mã #" + id));
        return toDetailDto(vehicle);
    }

    @Override
    public List<VehicleDetailDto> getVehiclesForComparison(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        List<VehicleDetailDto> list = new ArrayList<>();
        for (Long id : ids) {
            vehicleRepository.findWithDetailsById(id)
                    .filter(v -> v.getStatus() == VehicleStatus.ACTIVE)
                    .map(this::toDetailDto)
                    .ifPresent(list::add);
        }
        return list;
    }

    @Override
    public CategoryComponent getCategoryTree() {
        List<Category> allCategories = categoryRepository.findAll();
        Map<Long, Integer> countsByCategoryId = new HashMap<>();
        for (Object[] row : vehicleRepository.countGroupedByCategoryAndStatus(VehicleStatus.ACTIVE)) {
            if (row != null && row.length >= 2 && row[0] != null && row[1] != null) {
                countsByCategoryId.put(((Number) row[0]).longValue(), ((Number) row[1]).intValue());
            }
        }

        Map<Long, List<Category>> childrenMap = new HashMap<>();
        List<Category> roots = new ArrayList<>();
        for (Category c : allCategories) {
            if (c.getParent() == null) {
                roots.add(c);
            } else {
                childrenMap.computeIfAbsent(c.getParent().getId(), k -> new ArrayList<>()).add(c);
            }
        }

        CategoryGroup rootGroup = new CategoryGroup(null, "Tất cả xe");
        for (Category root : roots) {
            rootGroup.add(buildNode(root, childrenMap, countsByCategoryId));
        }
        return rootGroup;
    }

    @Override
    public List<BrandOptionDto> getAllBrands() {
        return brandRepository.findAll(Sort.by(Sort.Direction.ASC, "name"))
                .stream()
                .map(b -> new BrandOptionDto(b.getId(), b.getName()))
                .toList();
    }

    @Override
    public List<String> getAvailableColors() {
        return vehicleVariantRepository.findDistinctColorNames();
    }

    private CategoryComponent buildNode(Category category,
                                        Map<Long, List<Category>> childrenMap,
                                        Map<Long, Integer> countsByCategoryId) {
        List<Category> childEntities = childrenMap.getOrDefault(category.getId(), List.of());
        int directCount = countsByCategoryId.getOrDefault(category.getId(), 0);
        if (childEntities.isEmpty()) {
            return new CategoryLeaf(category.getId(), category.getName(), directCount);
        }
        CategoryGroup group = new CategoryGroup(category.getId(), category.getName(), directCount);
        for (Category child : childEntities) {
            group.add(buildNode(child, childrenMap, countsByCategoryId));
        }
        return group;
    }

    private Set<Long> resolveDescendantCategoryIds(Long rootCategoryId) {
        if (rootCategoryId == null) {
            return Set.of();
        }
        List<Category> allCategories = categoryRepository.findAll();
        Map<Long, List<Long>> childrenByParent = new HashMap<>();
        for (Category c : allCategories) {
            if (c.getParent() != null) {
                childrenByParent.computeIfAbsent(c.getParent().getId(), k -> new ArrayList<>()).add(c.getId());
            }
        }
        Set<Long> collected = new HashSet<>();
        List<Long> queue = new ArrayList<>();
        queue.add(rootCategoryId);
        while (!queue.isEmpty()) {
            Long current = queue.remove(0);
            if (collected.add(current)) {
                queue.addAll(childrenByParent.getOrDefault(current, List.of()));
            }
        }
        return collected;
    }

    private Specification<Vehicle> buildSpecification(VehicleFilterDto filter, Set<Long> categoryIds) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("status"), VehicleStatus.ACTIVE));

            if (filter.keyword() != null) {
                String pattern = "%" + filter.keyword().toLowerCase() + "%";
                Predicate byName = cb.like(cb.lower(root.get("name")), pattern);
                Predicate byBrand = cb.like(cb.lower(root.get("brand").get("name")), pattern);
                predicates.add(cb.or(byName, byBrand));
            }
            if (filter.vehicleType() != null) {
                predicates.add(cb.equal(root.get("vehicleType"), filter.vehicleType()));
            }
            if (filter.brandId() != null) {
                predicates.add(cb.equal(root.get("brand").get("id"), filter.brandId()));
            }
            if (categoryIds != null && !categoryIds.isEmpty()) {
                predicates.add(root.get("category").get("id").in(categoryIds));
            }
            if (filter.minPrice() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("basePrice"), filter.minPrice()));
            }
            if (filter.maxPrice() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("basePrice"), filter.maxPrice()));
            }
            if (filter.minCc() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("engineCc"), filter.minCc()));
            }
            if (filter.maxCc() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("engineCc"), filter.maxCc()));
            }
            if (filter.color() != null) {
                query.distinct(true);
                Join<Vehicle, VehicleVariant> variantJoin = root.join("variants", JoinType.INNER);
                predicates.add(cb.like(cb.lower(variantJoin.get("colorName")), "%" + filter.color().toLowerCase() + "%"));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private VehicleSummaryDto toSummaryDto(Vehicle v) {
        int totalStock = v.getVariants().stream()
                .mapToInt(vv -> vv.getStockQty() != null ? vv.getStockQty() : 0)
                .sum();
        List<String> colors = v.getVariants().stream()
                .map(VehicleVariant::getColorName)
                .distinct()
                .toList();
        return new VehicleSummaryDto(
                v.getId(),
                v.getName(),
                v.getBrand().getName(),
                v.getVehicleType(),
                v.getVehicleType().getDisplayName(),
                v.getBasePrice(),
                v.getEngineCc(),
                v.getImageUrl(),
                totalStock,
                colors
        );
    }

    private VehicleDetailDto toDetailDto(Vehicle v) {
        Integer gearCount = null;
        String clutchType = null;
        Double trunkCapacity = null;
        Boolean smartKey = null;
        if (v instanceof Motorbike m) {
            gearCount = m.getGearCount();
            clutchType = m.getClutchType();
        } else if (v instanceof Scooter s) {
            trunkCapacity = s.getTrunkCapacity();
            smartKey = s.getSmartKey();
        }

        List<VehicleVariantDto> variantDtos = v.getVariants().stream()
                .map(vv -> {
                    BigDecimal adj = vv.getPriceAdjustment() != null ? vv.getPriceAdjustment() : BigDecimal.ZERO;
                    return new VehicleVariantDto(
                            vv.getId(),
                            vv.getColorName(),
                            vv.getColorHex(),
                            adj,
                            v.getBasePrice().add(adj),
                            vv.getStockQty(),
                            vv.getSku()
                    );
                })
                .toList();

        return new VehicleDetailDto(
                v.getId(),
                v.getName(),
                v.getVehicleType(),
                v.getVehicleType().getDisplayName(),
                v.getBrand().getId(),
                v.getBrand().getName(),
                v.getCategory().getId(),
                v.getCategory().getName(),
                v.getBasePrice(),
                v.getEngineCc(),
                v.getFuelConsumption(),
                v.getWeight(),
                v.getSeatHeight(),
                v.getImageUrl(),
                v.getDescription(),
                v.getStatus(),
                gearCount,
                clutchType,
                trunkCapacity,
                smartKey,
                variantDtos
        );
    }
}
