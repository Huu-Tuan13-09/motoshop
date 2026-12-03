package com.motoshop.controller.admin;

import com.motoshop.model.enums.VehicleStatus;
import com.motoshop.service.AdminActionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.security.Principal;

/**
 * Controller dieu chinh ton kho, gia ban va trang thai xe qua pattern Command (chi Admin).
 */
@Controller
@RequestMapping("/admin/stock")
public class AdminStockController {

    private final AdminActionService adminActionService;

    public AdminStockController(AdminActionService adminActionService) {
        this.adminActionService = adminActionService;
    }

    @GetMapping
    public String listStock(Model model) {
        model.addAttribute("rows", adminActionService.listStockVariants());
        model.addAttribute("statuses", VehicleStatus.values());
        return "admin/stock";
    }

    @PostMapping("/variants/{variantId}")
    public String adjustStock(@PathVariable Long variantId,
                              @RequestParam int stockQty,
                              Principal principal,
                              RedirectAttributes redirectAttributes) {
        try {
            adminActionService.adjustVariantStock(variantId, stockQty, principal.getName());
            redirectAttributes.addFlashAttribute("successMessage",
                    "Đã điều chỉnh tồn kho biến thể #" + variantId + " (đã ghi nhật ký Command).");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/stock";
    }

    @PostMapping("/vehicles/{vehicleId}/price")
    public String updatePrice(@PathVariable Long vehicleId,
                              @RequestParam BigDecimal basePrice,
                              Principal principal,
                              RedirectAttributes redirectAttributes) {
        try {
            adminActionService.updateVehiclePrice(vehicleId, basePrice, principal.getName());
            redirectAttributes.addFlashAttribute("successMessage",
                    "Đã cập nhật giá bán mẫu xe #" + vehicleId + " (đã ghi nhật ký Command).");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/stock";
    }

    @PostMapping("/vehicles/{vehicleId}/status")
    public String changeStatus(@PathVariable Long vehicleId,
                               @RequestParam VehicleStatus status,
                               Principal principal,
                               RedirectAttributes redirectAttributes) {
        adminActionService.changeVehicleStatus(vehicleId, status, principal.getName());
        redirectAttributes.addFlashAttribute("successMessage",
                "Đã đổi trạng thái mẫu xe #" + vehicleId + " sang " + status.getDisplayName() + ".");
        return "redirect:/admin/stock";
    }
}
