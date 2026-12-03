package com.motoshop.controller.web;

import com.motoshop.dto.RegisterRequest;
import com.motoshop.exception.DuplicateEmailException;
import com.motoshop.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller xu ly dang nhap, dang ky va trang tu choi truy cap.
 */
@Controller
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "web/login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        if (!model.containsAttribute("registerRequest")) {
            model.addAttribute("registerRequest", new RegisterRequest());
        }
        return "web/register";
    }

    @PostMapping("/register")
    public String handleRegister(@Valid @ModelAttribute("registerRequest") RegisterRequest registerRequest,
                                 BindingResult bindingResult,
                                 RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "web/register";
        }
        try {
            authService.registerCustomer(registerRequest);
        } catch (DuplicateEmailException ex) {
            bindingResult.rejectValue("email", "duplicate", ex.getMessage());
            return "web/register";
        } catch (IllegalArgumentException ex) {
            bindingResult.rejectValue("confirmPassword", "mismatch", ex.getMessage());
            return "web/register";
        }

        redirectAttributes.addFlashAttribute("registerSuccess",
                "Đăng ký tài khoản thành công! Vui lòng đăng nhập.");
        return "redirect:/login?registered";
    }

    @GetMapping("/403")
    public String accessDenied() {
        return "error/403";
    }
}
