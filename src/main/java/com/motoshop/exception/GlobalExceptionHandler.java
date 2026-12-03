package com.motoshop.exception;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * Xu ly ngoai le tap trung cho tang MVC.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public String handleUnexpectedException(Exception ex, Model model) {
        model.addAttribute("errorTitle", "Đã xảy ra lỗi");
        model.addAttribute("errorMessage", ex.getMessage() != null ? ex.getMessage() : "Hệ thống gặp sự cố không mong muốn.");
        return "error/error";
    }
}
