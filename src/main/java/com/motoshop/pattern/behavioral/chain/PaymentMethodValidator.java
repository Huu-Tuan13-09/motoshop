package com.motoshop.pattern.behavioral.chain;

import com.motoshop.exception.OrderValidationException;

/**
 * Mat xich 5: Kiem tra phuong thuc thanh toan duoc chon.
 */
public class PaymentMethodValidator extends OrderValidationHandler {

    @Override
    protected void doValidate(OrderValidationContext context) {
        if (context.getPaymentMethod() == null) {
            throw new OrderValidationException("Vui lòng chọn phương thức thanh toán.");
        }
    }
}
