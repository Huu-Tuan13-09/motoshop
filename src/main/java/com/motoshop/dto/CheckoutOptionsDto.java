package com.motoshop.dto;

import com.motoshop.model.enums.PaymentMethod;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Du lieu tuy chon hien thi tren trang thanh toan checkout.
 */
public record CheckoutOptionsDto(
        List<QuoteOptionsDto.AccessoryOptionDto> accessories,
        List<QuoteOptionsDto.InsuranceOptionDto> insurancePackages,
        Map<String, String> provinces,
        PaymentMethod[] paymentMethods,
        BigDecimal depositPercentRate
) {
}
