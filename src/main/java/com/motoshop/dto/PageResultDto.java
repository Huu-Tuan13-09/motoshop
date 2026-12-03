package com.motoshop.dto;

import java.util.List;

/**
 * Ket qua phan trang bat bien co the cache trong Proxy.
 */
public record PageResultDto<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
}
