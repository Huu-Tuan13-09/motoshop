package com.motoshop.service;

import com.motoshop.dto.CategoryDto;
import com.motoshop.dto.CategoryForm;
import com.motoshop.dto.CategoryOptionDto;

import java.util.List;

/**
 * Nghiep vu quan tri cay danh muc xe (chi Admin).
 */
public interface AdminCategoryService {

    List<CategoryDto> listAll();

    List<CategoryOptionDto> listParentOptions(Long excludeId);

    CategoryForm getForm(Long id);

    Long create(CategoryForm form);

    void update(Long id, CategoryForm form);

    void delete(Long id);
}
