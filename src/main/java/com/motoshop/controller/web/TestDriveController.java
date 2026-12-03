package com.motoshop.controller.web;

import com.motoshop.dto.TestDriveForm;
import com.motoshop.exception.IllegalStateTransitionException;
import com.motoshop.service.TestDriveService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

/**
 * Controller dat lich lai thu xe cho khach hang da dang nhap.
 */
@Controller
@RequestMapping("/test-drive")
public class TestDriveController {

    private final TestDriveService testDriveService;

    public TestDriveController(TestDriveService testDriveService) {
        this.testDriveService = testDriveService;
    }

    @GetMapping
    public String testDrivePage(@RequestParam(required = false) Long vehicleId,
                                Principal principal,
                                Model model) {
        TestDriveForm form = new TestDriveForm();
        if (vehicleId != null) {
            form.setVehicleId(vehicleId);
        }
        model.addAttribute("testDriveForm", form);
        populateModel(principal, model);
        return "web/test-drive";
    }

    @PostMapping
    public String createBooking(@Valid @ModelAttribute("testDriveForm") TestDriveForm form,
                                BindingResult bindingResult,
                                Principal principal,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateModel(principal, model);
            return "web/test-drive";
        }
        try {
            Long id = testDriveService.bookTestDrive(principal.getName(), form);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Đã đăng ký lịch lái thử #" + id + " (Chờ xác nhận).");
            return "redirect:/test-drive";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            populateModel(principal, model);
            return "web/test-drive";
        }
    }

    @PostMapping("/{id}/cancel")
    public String cancelBooking(@PathVariable Long id,
                                Principal principal,
                                RedirectAttributes redirectAttributes) {
        try {
            testDriveService.cancelByCustomer(id, principal.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Đã hủy lịch hẹn lái thử #" + id + ".");
        } catch (IllegalStateTransitionException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/test-drive";
    }

    private void populateModel(Principal principal, Model model) {
        model.addAttribute("vehicles", testDriveService.listActiveVehicleOptions());
        model.addAttribute("bookings", testDriveService.getBookingsForCustomer(principal.getName()));
    }
}
