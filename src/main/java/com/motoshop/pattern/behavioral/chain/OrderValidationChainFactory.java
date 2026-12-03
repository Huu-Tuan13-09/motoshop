package com.motoshop.pattern.behavioral.chain;

/**
 * Tao chuoi kiem tra don hang chuan 5 mat xich.
 */
public final class OrderValidationChainFactory {

    private OrderValidationChainFactory() {
    }

    public static OrderValidationHandler createDefaultChain() {
        OrderValidationHandler customer = new CustomerInfoValidator();
        OrderValidationHandler stock = new StockValidator();
        OrderValidationHandler promotion = new PromotionValidator();
        OrderValidationHandler deposit = new DepositAmountValidator();
        OrderValidationHandler paymentMethod = new PaymentMethodValidator();

        customer.setNext(stock)
                .setNext(promotion)
                .setNext(deposit)
                .setNext(paymentMethod);
        return customer;
    }
}
