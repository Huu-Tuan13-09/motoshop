package com.motoshop.controller.admin;

import com.motoshop.dto.VariantForm;
import com.motoshop.dto.VehicleForm;
import com.motoshop.model.enums.VehicleStatus;
import com.motoshop.model.enums.VehicleType;
import com.motoshop.service.AdminVehicleService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller quan tri CRUD va nhan ban xe (chi Admin).
 */
@Controller
@RequestMapping("/admin/vehicles")
public class AdminVehicleController {

    private final AdminVehicleService adminVehicleService;

    public AdminVehicleController(AdminVehicleService adminVehicleService) {
        this.adminVehicleService = adminVehicleService;
    }

    @GetMapping
    public String listVehicles(Model model) {
        model.addAttribute("vehicles", adminVehicleService.listAllVehicles());
        return "admin/vehicles";
    }

    @GetMapping("/new")
    public String newVehicleForm(Model model) {
        model.addAttribute("vehicleForm", new VehicleForm());
        populateFormOptions(model);
        model.addAttribute("isEdit", false);
        return "admin/vehicle-form";
    }

    @PostMapping
    public String createVehicle(@Valid @ModelAttribute("vehicleForm") VehicleForm vehicleForm,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateFormOptions(model);
            model.addAttribute("isEdit", false);
            return "admin/vehicle-form";
        }
        adminVehicleService.createVehicle(vehicleForm);
        redirectAttributes.addFlashAttribute("successMessage", "Đã thêm mẫu xe mới thành công.");
        return "redirect:/admin/vehicles";
    }

    @GetMapping("/{id}/edit")
    public String editVehicleForm(@PathVariable Long id, Model model) {
        model.addAttribute("vehicleForm", adminVehicleService.getVehicleForm(id));
        model.addAttribute("variants", adminVehicleService.getVariants(id));
        if (!model.containsAttribute("variantForm")) {
            model.addAttribute("variantForm", new VariantForm());
        }
        populateFormOptions(model);
        model.addAttribute("isEdit", true);
        return "admin/vehicle-form";
    }

    @PostMapping("/{id}")
    public String updateVehicle(@PathVariable Long id,
                                @Valid @ModelAttribute("vehicleForm") VehicleForm vehicleForm,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            vehicleForm.setId(id);
            model.addAttribute("variants", adminVehicleService.getVariants(id));
            model.addAttribute("variantForm", new VariantForm());
            populateFormOptions(model);
            model.addAttribute("isEdit", true);
            return "admin/vehicle-form";
        }
        adminVehicleService.updateVehicle(id, vehicleForm);
        redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật mẫu xe #" + id + ".");
        return "redirect:/admin/vehicles";
    }

    @PostMapping("/{id}/clone")
    public String cloneVehicle(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Long clonedId = adminVehicleService.cloneVehicle(id);
        redirectAttributes.addFlashAttribute("successMessage",
                "Đã tạo bản sao (#" + clonedId + ") ở trạng thái Nháp. Vui lòng cập nhật thông tin.");
        return "redirect:/admin/vehicles/" + clonedId + "/edit";
    }

    @PostMapping("/{id}/variants")
    public String addVariant(@PathVariable Long id,
                             @Valid @ModelAttribute("variantForm") VariantForm variantForm,
                             BindingResult bindingResult,
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Thông tin phiên bản màu chưa hợp lệ.");
            return "redirect:/admin/vehicles/" + id + "/edit";
        }
        adminVehicleService.addVariant(id, variantForm);
        redirectAttributes.addFlashAttribute("successMessage", "Đã thêm phiên bản màu mới.");
        return "redirect:/admin/vehicles/" + id + "/edit";
    }

    @PostMapping("/{id}/variants/{variantId}/delete")
    public String deleteVariant(@PathVariable Long id,
                                @PathVariable Long variantId,
                                RedirectAttributes redirectAttributes) {
        adminVehicleService.deleteVariant(id, variantId);
        redirectAttributes.addFlashAttribute("successMessage", "Đã xóa phiên bản màu.");
        return "redirect:/admin/vehicles/" + id + "/edit";
    }

    @PostMapping("/{id}/delete")
    public String deleteVehicle(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        adminVehicleService.deleteVehicle(id);
        redirectAttributes.addFlashAttribute("successMessage", "Đã xóa mẫu xe #" + id + ".");
        return "redirect:/admin/vehicles";
    }

    private void populateFormOptions(Model model) {
        model.addAttribute("brands", adminVehicleService.getBrandOptions());
        model.addAttribute("categories", adminVehicleService.getCategoryOptions());
        model.addAttribute("vehicleTypes", VehicleType.values());
        model.addAttribute("statuses", VehicleStatus.values());
    }
}
