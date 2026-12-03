package com.motoshop.exception;

/**
 * Ngoai le khi email dang ky da ton tai trong he thong.
 */
public class DuplicateEmailException extends RuntimeException {
    public DuplicateEmailException(String message) {
        super(message);
    }
}
