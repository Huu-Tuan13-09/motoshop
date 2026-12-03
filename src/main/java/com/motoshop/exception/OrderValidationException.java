package com.motoshop.exception;

/**
 * Ngoai le nghiep vu khi du lieu don hang khong vuot qua chuoi kiem tra.
 */
public class OrderValidationException extends RuntimeException {
    public OrderValidationException(String message) {
        super(message);
    }
}
