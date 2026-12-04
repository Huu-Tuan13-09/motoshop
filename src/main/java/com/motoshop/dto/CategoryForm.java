package com.motoshop.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Form them moi va cap nhat danh muc xe.
 */
public class CategoryForm {

    private Long id;

    @NotBlank(message = "Tên danh mục không được để trống.")
    private String name;

    private Long parentId;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }
}
