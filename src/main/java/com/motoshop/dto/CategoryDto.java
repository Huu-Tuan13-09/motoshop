package com.motoshop.dto;

/**
 * Dong du lieu danh muc xe trong trang quan tri.
 */
public record CategoryDto(
        Long id,
        String name,
        Long parentId,
        String parentName,
        int childCount
) {
}
