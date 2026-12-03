package com.motoshop.pattern.behavioral.chain;

import com.motoshop.exception.OrderValidationException;
import com.motoshop.model.entity.VehicleVariant;
import com.motoshop.model.enums.VehicleStatus;

/**
 * Mat xich 2: Kiem tra so luong va ton kho cua tung xe trong don.
 */
public class StockValidator extends OrderValidationHandler {

    @Override
    protected void doValidate(OrderValidationContext context) {
        if (context.getItems() == null || context.getItems().isEmpty()) {
            throw new OrderValidationException("Giỏ hàng đang trống, vui lòng chọn ít nhất một mẫu xe.");
        }
        for (OrderValidationContext.RequestedItem item : context.getItems()) {
            VehicleVariant variant = item.variant();
            if (variant == null || variant.getVehicle() == null) {
                throw new OrderValidationException("Phiên bản xe trong đơn không hợp lệ.");
            }
            if (variant.getVehicle().getStatus() != VehicleStatus.ACTIVE) {
                throw new OrderValidationException("Mẫu xe " + variant.getVehicle().getName() + " hiện không mở bán.");
            }
            if (item.quantity() <= 0) {
                throw new OrderValidationException("Số lượng đặt mua phải lớn hơn 0.");
            }
            int available = variant.getStockQty() != null ? variant.getStockQty() : 0;
            if (available < item.quantity()) {
                throw new OrderValidationException(
                        "Xe " + variant.getVehicle().getName() + " (" + variant.getColorName()
                                + ") chỉ còn " + available + " xe trong kho.");
            }
        }
    }
}
