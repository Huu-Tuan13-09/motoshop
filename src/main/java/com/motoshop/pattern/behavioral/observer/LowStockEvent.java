package com.motoshop.pattern.behavioral.observer;

/**
 * Su kien canh bao ton kho thap khi so luong phien ban xe giam xuong duoi nguong.
 */
public record LowStockEvent(
        Long variantId,
        String vehicleName,
        String colorName,
        String sku,
        int remainingQty
) {
}
