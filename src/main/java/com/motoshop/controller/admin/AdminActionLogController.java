package com.motoshop.controller.admin;

import com.motoshop.exception.IllegalStateTransitionException;
import com.motoshop.service.AdminActionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller xem nhat ky thao tac Admin va hoan tac bang Command (chi Admin).
 */
@Controller
@RequestMapping("/admin/action-log")
public class AdminActionLogController {

    private final AdminActionService adminActionService;

    public AdminActionLogController(AdminActionService adminActionService) {
        this.adminActionService = adminActionService;
    }

    @GetMapping
    public String viewLogs(Model model) {
        model.addAttribute("logs", adminActionService.listActionLogs());
        return "admin/action-log";
    }

    @PostMapping("/undo")
    public String undoLatest(RedirectAttributes redirectAttributes) {
        try {
            String desc = adminActionService.undoLatestAction();
            redirectAttributes.addFlashAttribute("successMessage", "Đã hoàn tác lệnh gần nhất: " + desc);
        } catch (IllegalStateTransitionException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/action-log";
    }

    @PostMapping("/{id}/undo")
    public String undoById(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            String desc = adminActionService.undoActionById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Đã hoàn tác lệnh #" + id + ": " + desc);
        } catch (IllegalStateTransitionException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/action-log";
    }
}
