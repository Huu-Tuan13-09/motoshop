package com.motoshop.dto;

import java.util.List;

/**
 * Ket qua phan trang theo con tro (Cursor-based Pagination) chuan RESTful API.
 *
 * @param items      Danh sach phan tu cua trang hien tai
 * @param nextCursor Con tro de tai trang tiep theo (null neu het du lieu)
 * @param hasNext    Con du lieu phia sau hay khong
 * @param limit      Kich thuoc trang yeu cau
 */
public record CursorPageDto<T>(
        List<T> items,
        Long nextCursor,
        boolean hasNext,
        int limit
) {
    public static <T> CursorPageDto<T> of(List<T> fetchedPlusOne, int limit, java.util.function.Function<T, Long> idExtractor) {
        boolean hasNext = fetchedPlusOne.size() > limit;
        List<T> pageItems = hasNext ? fetchedPlusOne.subList(0, limit) : fetchedPlusOne;
        Long nextCursor = (hasNext && !pageItems.isEmpty())
                ? idExtractor.apply(pageItems.get(pageItems.size() - 1))
                : null;
        return new CursorPageDto<>(List.copyOf(pageItems), nextCursor, hasNext, limit);
    }
}
