package com.motoshop.exception;

/**
 * Ngoai le khi chuyen trang thai don hang khong hop le theo State pattern.
 */
public class IllegalStateTransitionException extends RuntimeException {
    public IllegalStateTransitionException(String message) {
        super(message);
    }
}
