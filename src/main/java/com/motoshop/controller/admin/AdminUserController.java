package com.motoshop.controller.admin;

import com.motoshop.model.enums.Role;
import com.motoshop.service.AdminUserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;

/**
 * Controller quan tri danh sach tai khoan va vai tro (chi Admin).
 */
@Controller
@RequestMapping("/admin/users")
public class AdminUserController {

    private final AdminUserService adminUserService;

    public AdminUserController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    @GetMapping
    public String listUsers(Model model) {
        model.addAttribute("users", adminUserService.listAllUsers());
        model.addAttribute("assignableRoles", List.of(Role.CUSTOMER, Role.STAFF, Role.ADMIN));
        return "admin/users";
    }

    @PostMapping("/{id}/role")
    public String updateRole(@PathVariable Long id,
                             @RequestParam Role role,
                             Principal principal,
                             RedirectAttributes redirectAttributes) {
        try {
            adminUserService.updateUserRole(id, role, principal.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật vai trò người dùng #" + id + ".");
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/{id}/toggle-enabled")
    public String toggleEnabled(@PathVariable Long id,
                                Principal principal,
                                RedirectAttributes redirectAttributes) {
        try {
            adminUserService.toggleUserEnabled(id, principal.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Đã đổi trạng thái hoạt động tài khoản #" + id + ".");
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/users";
    }
}
