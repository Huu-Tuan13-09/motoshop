package com.motoshop.controller.admin;

import com.motoshop.exception.IllegalStateTransitionException;
import com.motoshop.model.enums.TestDriveStatus;
import com.motoshop.service.TestDriveService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller quan ly lich lai thu cho Staff va Admin.
 */
@Controller
@RequestMapping("/admin/test-drives")
public class AdminTestDriveController {

    private final TestDriveService testDriveService;

    public AdminTestDriveController(TestDriveService testDriveService) {
        this.testDriveService = testDriveService;
    }

    @GetMapping
    public String listBookings(Model model) {
        model.addAttribute("bookings", testDriveService.listAllBookings());
        return "admin/test-drives";
    }

    @PostMapping("/{id}/status")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam TestDriveStatus status,
                               RedirectAttributes redirectAttributes) {
        try {
            testDriveService.updateStatus(id, status);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Đã cập nhật lịch lái thử #" + id + " sang trạng thái " + status.getDisplayName() + ".");
        } catch (IllegalStateTransitionException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/test-drives";
    }
}
