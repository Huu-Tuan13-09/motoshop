package com.motoshop.service.impl;

import com.motoshop.dto.CategoryDto;
import com.motoshop.dto.CategoryForm;
import com.motoshop.dto.CategoryOptionDto;
import com.motoshop.exception.ResourceNotFoundException;
import com.motoshop.model.entity.Category;
import com.motoshop.pattern.structural.proxy.CachedVehicleCatalogProxy;
import com.motoshop.repository.CategoryRepository;
import com.motoshop.repository.VehicleRepository;
import com.motoshop.service.AdminCategoryService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Cai dat quan tri CRUD danh muc xe va xoa cache Proxy khi thay doi cay danh muc.
 */
@Service
public class AdminCategoryServiceImpl implements AdminCategoryService {

    private final CategoryRepository categoryRepository;
    private final VehicleRepository vehicleRepository;
    private final CachedVehicleCatalogProxy catalogProxy;

    public AdminCategoryServiceImpl(CategoryRepository categoryRepository,
                                    VehicleRepository vehicleRepository,
                                    CachedVehicleCatalogProxy catalogProxy) {
        this.categoryRepository = categoryRepository;
        this.vehicleRepository = vehicleRepository;
        this.catalogProxy = catalogProxy;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryDto> listAll() {
        return categoryRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(c -> new CategoryDto(
                        c.getId(),
                        c.getName(),
                        c.getParent() != null ? c.getParent().getId() : null,
                        c.getParent() != null ? c.getParent().getName() : "Danh mục gốc",
                        c.getChildren() != null ? c.getChildren().size() : 0
                ))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryOptionDto> listParentOptions(Long excludeId) {
        return categoryRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .filter(c -> excludeId == null || !c.getId().equals(excludeId))
                .map(c -> new CategoryOptionDto(c.getId(), c.getName(), buildPathLabel(c)))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryForm getForm(Long id) {
        Category c = findOrThrow(id);
        CategoryForm form = new CategoryForm();
        form.setId(c.getId());
        form.setName(c.getName());
        form.setParentId(c.getParent() != null ? c.getParent().getId() : null);
        return form;
    }

    @Override
    @Transactional
    public Long create(CategoryForm form) {
        Category category = new Category();
        category.setName(form.getName().trim());
        category.setParent(resolveParent(form.getParentId(), null));
        Long savedId = categoryRepository.save(category).getId();
        catalogProxy.evictAll();
        return savedId;
    }

    @Override
    @Transactional
    public void update(Long id, CategoryForm form) {
        Category category = findOrThrow(id);
        category.setName(form.getName().trim());
        category.setParent(resolveParent(form.getParentId(), id));
        categoryRepository.save(category);
        catalogProxy.evictAll();
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Category category = findOrThrow(id);
        if (categoryRepository.existsByParentId(id)) {
            throw new IllegalStateException("Không thể xóa danh mục đang có danh mục con.");
        }
        if (vehicleRepository.existsByCategoryId(id)) {
            throw new IllegalStateException("Không thể xóa danh mục đang được gán cho mẫu xe.");
        }
        categoryRepository.delete(category);
        catalogProxy.evictAll();
    }

    private Category findOrThrow(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục #" + id));
    }

    private Category resolveParent(Long parentId, Long currentId) {
        if (parentId == null) {
            return null;
        }
        if (currentId != null && parentId.equals(currentId)) {
            throw new IllegalArgumentException("Danh mục không thể chọn chính nó làm danh mục cha.");
        }
        Category parent = findOrThrow(parentId);
        Category cursor = parent;
        while (cursor != null) {
            if (currentId != null && cursor.getId().equals(currentId)) {
                throw new IllegalArgumentException("Không thể chọn danh mục con làm danh mục cha (tạo vòng lặp).");
            }
            cursor = cursor.getParent();
        }
        return parent;
    }

    private String buildPathLabel(Category category) {
        if (category.getParent() == null) {
            return category.getName();
        }
        return category.getParent().getName() + " > " + category.getName();
    }
}
