package com.motoshop.exception;

/**
 * Ngoai le khi cong thanh toan mo phong tu choi giao dich.
 */
public class PaymentFailedException extends RuntimeException {
    public PaymentFailedException(String message) {
        super(message);
    }

    public PaymentFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}
