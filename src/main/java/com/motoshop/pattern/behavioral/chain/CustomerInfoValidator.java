package com.motoshop.pattern.behavioral.chain;

import com.motoshop.exception.OrderValidationException;
import com.motoshop.model.entity.User;

/**
 * Mat xich 1: Kiem tra thong tin khach hang dat don.
 */
public class CustomerInfoValidator extends OrderValidationHandler {

    @Override
    protected void doValidate(OrderValidationContext context) {
        User customer = context.getCustomer();
        if (customer == null || !customer.isEnabled()) {
            throw new OrderValidationException("Tài khoản khách hàng không hợp lệ hoặc đã bị khóa.");
        }
        if (customer.getFullName() == null || customer.getFullName().isBlank()) {
            throw new OrderValidationException("Vui lòng cập nhật họ tên trước khi đặt hàng.");
        }
        if (customer.getPhone() == null || customer.getPhone().isBlank()) {
            throw new OrderValidationException("Vui lòng cung cấp số điện thoại liên hệ hợp lệ.");
        }
    }
}
