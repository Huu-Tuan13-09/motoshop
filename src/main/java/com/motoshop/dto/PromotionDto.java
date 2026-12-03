package com.motoshop.dto;

import com.motoshop.model.enums.PromotionType;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Dong du lieu ma khuyen mai tren man hinh quan tri.
 */
public record PromotionDto(
        Long id,
        String code,
        PromotionType type,
        String typeLabel,
        BigDecimal promoValue,
        LocalDate validFrom,
        LocalDate validTo,
        boolean active
) {
}
