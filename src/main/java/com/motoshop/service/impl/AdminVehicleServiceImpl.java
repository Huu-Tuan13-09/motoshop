package com.motoshop.service.impl;

import com.motoshop.dto.AdminVehicleRowDto;
import com.motoshop.dto.BrandOptionDto;
import com.motoshop.dto.CategoryOptionDto;
import com.motoshop.dto.CursorPageDto;
import com.motoshop.dto.VariantForm;
import com.motoshop.dto.VehicleForm;
import com.motoshop.dto.VehicleVariantDto;
import org.springframework.data.domain.PageRequest;
import java.time.LocalDateTime;
import com.motoshop.exception.ResourceNotFoundException;
import com.motoshop.model.entity.Brand;
import com.motoshop.model.entity.Category;
import com.motoshop.model.entity.Motorbike;
import com.motoshop.model.entity.Scooter;
import com.motoshop.model.entity.Vehicle;
import com.motoshop.model.entity.VehicleVariant;
import com.motoshop.model.enums.VehicleStatus;
import com.motoshop.pattern.creational.factory.VehicleCreatorRegistry;
import com.motoshop.pattern.structural.proxy.CachedVehicleCatalogProxy;
import com.motoshop.repository.BrandRepository;
import com.motoshop.repository.CategoryRepository;
import com.motoshop.repository.VehicleRepository;
import com.motoshop.repository.VehicleVariantRepository;
import com.motoshop.service.AdminVehicleService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Cai dat quan tri CRUD xe (dung Factory Method tao xe, Prototype nhan ban, Proxy evict cache).
 */
@Service
public class AdminVehicleServiceImpl implements AdminVehicleService {

    private final VehicleRepository vehicleRepository;
    private final BrandRepository brandRepository;
    private final CategoryRepository categoryRepository;
    private final VehicleVariantRepository vehicleVariantRepository;
    private final CachedVehicleCatalogProxy catalogProxy;
    private final VehicleCreatorRegistry creatorRegistry = new VehicleCreatorRegistry();

    public AdminVehicleServiceImpl(VehicleRepository vehicleRepository,
                                   BrandRepository brandRepository,
                                   CategoryRepository categoryRepository,
                                   VehicleVariantRepository vehicleVariantRepository,
                                   CachedVehicleCatalogProxy catalogProxy) {
        this.vehicleRepository = vehicleRepository;
        this.brandRepository = brandRepository;
        this.categoryRepository = categoryRepository;
        this.vehicleVariantRepository = vehicleVariantRepository;
        this.catalogProxy = catalogProxy;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminVehicleRowDto> listAllVehicles() {
        return vehicleRepository.findAll(Sort.by(Sort.Direction.DESC, "id"))
                .stream()
                .map(this::toRowDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CursorPageDto<AdminVehicleRowDto> listVehiclesCursor(Long cursor, int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 50));
        List<Long> idsPlusOne = vehicleRepository.findAdminCursorIds(cursor, PageRequest.of(0, safeLimit + 1));
        if (idsPlusOne.isEmpty()) {
            return new CursorPageDto<>(List.of(), null, false, safeLimit);
        }
        boolean hasNext = idsPlusOne.size() > safeLimit;
        List<Long> pageIds = hasNext ? idsPlusOne.subList(0, safeLimit) : idsPlusOne;
        List<AdminVehicleRowDto> items = vehicleRepository.findAllByIdInOrderByIdDesc(pageIds)
                .stream()
                .map(this::toRowDto)
                .toList();
        Long nextCursor = (hasNext && !items.isEmpty()) ? items.get(items.size() - 1).id() : null;
        return new CursorPageDto<>(items, nextCursor, hasNext, safeLimit);
    }

    private AdminVehicleRowDto toRowDto(Vehicle v) {
        return new AdminVehicleRowDto(
                v.getId(),
                v.getName(),
                v.getVehicleType(),
                v.getVehicleType().getDisplayName(),
                v.getBrand().getName(),
                v.getCategory().getName(),
                v.getBasePrice(),
                v.getStatus(),
                v.getStatus().getDisplayName(),
                v.getVariants().size(),
                v.getVariants().stream().mapToInt(vv -> vv.getStockQty() != null ? vv.getStockQty() : 0).sum()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public VehicleForm getVehicleForm(Long id) {
        Vehicle v = findVehicleOrThrow(id);
        VehicleForm form = new VehicleForm();
        form.setId(v.getId());
        form.setName(v.getName());
        form.setVehicleType(v.getVehicleType());
        form.setBrandId(v.getBrand().getId());
        form.setCategoryId(v.getCategory().getId());
        form.setBasePrice(v.getBasePrice());
        form.setEngineCc(v.getEngineCc());
        form.setFuelConsumption(v.getFuelConsumption());
        form.setWeight(v.getWeight());
        form.setSeatHeight(v.getSeatHeight());
        form.setImageUrl(v.getImageUrl());
        form.setDescription(v.getDescription());
        form.setStatus(v.getStatus());

        if (v instanceof Motorbike m) {
            form.setGearCount(m.getGearCount());
            form.setClutchType(m.getClutchType());
        } else if (v instanceof Scooter s) {
            form.setTrunkCapacity(s.getTrunkCapacity());
            form.setSmartKey(s.getSmartKey());
        }
        return form;
    }

    @Override
    @Transactional
    public Long createVehicle(VehicleForm form) {
        Brand brand = brandRepository.findById(form.getBrandId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hãng xe #" + form.getBrandId()));
        Category category = categoryRepository.findById(form.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục #" + form.getCategoryId()));

        Vehicle vehicle = creatorRegistry.createVehicle(form);
        vehicle.setBrand(brand);
        vehicle.setCategory(category);

        if (form.getInitialColorName() != null && !form.getInitialColorName().isBlank()) {
            VehicleVariant initialVariant = new VehicleVariant();
            initialVariant.setVehicle(vehicle);
            initialVariant.setColorName(form.getInitialColorName().trim());
            initialVariant.setColorHex(form.getInitialColorHex() != null && !form.getInitialColorHex().isBlank()
                    ? form.getInitialColorHex().trim() : "#1e293b");
            initialVariant.setPriceAdjustment(form.getInitialPriceAdjustment() != null
                    ? form.getInitialPriceAdjustment() : BigDecimal.ZERO);
            initialVariant.setStockQty(form.getInitialStockQty() != null ? form.getInitialStockQty() : 5);
            String rawSku = form.getInitialSku();
            String sku = (rawSku == null || rawSku.isBlank())
                    ? generateUniqueSku("MS-" + vehicle.getVehicleType().name().substring(0, 3))
                    : ensureUniqueSku(rawSku.trim().toUpperCase());
            initialVariant.setSku(sku);
            vehicle.getVariants().add(initialVariant);
        }

        Vehicle saved = vehicleRepository.save(vehicle);
        catalogProxy.evictAll();
        return saved.getId();
    }

    @Override
    @Transactional
    public void updateVehicle(Long id, VehicleForm form) {
        Vehicle vehicle = findVehicleOrThrow(id);
        Brand brand = brandRepository.findById(form.getBrandId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hãng xe #" + form.getBrandId()));
        Category category = categoryRepository.findById(form.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục #" + form.getCategoryId()));

        vehicle.setName(form.getName().trim());
        vehicle.setBrand(brand);
        vehicle.setCategory(category);
        vehicle.setBasePrice(form.getBasePrice());
        vehicle.setEngineCc(form.getEngineCc());
        vehicle.setFuelConsumption(form.getFuelConsumption());
        vehicle.setWeight(form.getWeight());
        vehicle.setSeatHeight(form.getSeatHeight());
        if (form.getImageUrl() != null && !form.getImageUrl().isBlank()) {
            vehicle.setImageUrl(form.getImageUrl().trim());
        }
        vehicle.setDescription(form.getDescription());
        vehicle.setStatus(form.getStatus() != null ? form.getStatus() : VehicleStatus.ACTIVE);

        if (vehicle instanceof Motorbike m) {
            m.setGearCount(form.getGearCount());
            m.setClutchType(form.getClutchType());
        } else if (vehicle instanceof Scooter s) {
            s.setTrunkCapacity(form.getTrunkCapacity());
            s.setSmartKey(Boolean.TRUE.equals(form.getSmartKey()));
        }

        vehicleRepository.save(vehicle);
        catalogProxy.evictAll();
    }

    @Override
    @Transactional
    public Long cloneVehicle(Long id) {
        Vehicle original = findVehicleOrThrow(id);
        Vehicle clone = original.copy();
        for (VehicleVariant variant : clone.getVariants()) {
            variant.setSku(ensureUniqueSku(variant.getSku()));
        }
        Vehicle saved = vehicleRepository.save(clone);
        catalogProxy.evictAll();
        return saved.getId();
    }

    @Override
    @Transactional
    public void deleteVehicle(Long id) {
        Vehicle vehicle = findVehicleOrThrow(id);
        vehicle.setDeleted(true);
        vehicle.setDeletedAt(LocalDateTime.now());
        vehicle.setStatus(VehicleStatus.DISCONTINUED);
        vehicleRepository.save(vehicle);
        catalogProxy.evictAll();
    }

    @Override
    @Transactional
    public void addVariant(Long vehicleId, VariantForm form) {
        Vehicle vehicle = findVehicleOrThrow(vehicleId);
        VehicleVariant variant = new VehicleVariant();
        variant.setVehicle(vehicle);
        variant.setColorName(form.getColorName().trim());
        variant.setColorHex(form.getColorHex() != null && !form.getColorHex().isBlank() ? form.getColorHex().trim() : "#1e293b");
        variant.setPriceAdjustment(form.getPriceAdjustment() != null ? form.getPriceAdjustment() : BigDecimal.ZERO);
        variant.setStockQty(form.getStockQty() != null ? form.getStockQty() : 0);
        variant.setSku(ensureUniqueSku(form.getSku().trim().toUpperCase()));
        vehicle.getVariants().add(variant);
        vehicleRepository.save(vehicle);
        catalogProxy.evictAll();
    }

    @Override
    @Transactional
    public void deleteVariant(Long vehicleId, Long variantId) {
        Vehicle vehicle = findVehicleOrThrow(vehicleId);
        vehicle.getVariants().removeIf(vv -> vv.getId().equals(variantId));
        vehicleRepository.save(vehicle);
        catalogProxy.evictAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehicleVariantDto> getVariants(Long vehicleId) {
        Vehicle v = findVehicleOrThrow(vehicleId);
        return v.getVariants().stream()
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
    }

    @Override
    @Transactional(readOnly = true)
    public List<BrandOptionDto> getBrandOptions() {
        return brandRepository.findAll(Sort.by(Sort.Direction.ASC, "name"))
                .stream()
                .map(b -> new BrandOptionDto(b.getId(), b.getName()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryOptionDto> getCategoryOptions() {
        return categoryRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .filter(c -> c.getChildren().isEmpty())
                .map(c -> new CategoryOptionDto(c.getId(), c.getName(), buildPath(c)))
                .toList();
    }

    private Vehicle findVehicleOrThrow(Long id) {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy mẫu xe #" + id));
    }

    private String buildPath(Category category) {
        List<String> parts = new ArrayList<>();
        Category curr = category;
        while (curr != null) {
            parts.add(0, curr.getName());
            curr = curr.getParent();
        }
        return String.join(" → ", parts);
    }

    private String ensureUniqueSku(String baseSku) {
        String candidate = baseSku;
        int suffix = 2;
        while (vehicleVariantRepository.existsBySku(candidate)) {
            candidate = baseSku + "-" + suffix++;
        }
        return candidate;
    }

    private String generateUniqueSku(String prefix) {
        String candidate;
        do {
            candidate = prefix + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        } while (vehicleVariantRepository.existsBySku(candidate));
        return candidate;
    }
}
