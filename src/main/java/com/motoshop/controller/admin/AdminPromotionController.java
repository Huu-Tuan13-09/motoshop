package com.motoshop.controller.admin;

import com.motoshop.dto.PromotionForm;
import com.motoshop.model.enums.PromotionType;
import com.motoshop.service.AdminPromotionService;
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
 * Controller quan tri ma khuyen mai (chi Admin).
 */
@Controller
@RequestMapping("/admin/promotions")
public class AdminPromotionController {

    private final AdminPromotionService promotionService;

    public AdminPromotionController(AdminPromotionService promotionService) {
        this.promotionService = promotionService;
    }

    @GetMapping
    public String listPromotions(Model model) {
        model.addAttribute("promotions", promotionService.listAll());
        return "admin/promotions";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("promotionForm", new PromotionForm());
        model.addAttribute("types", PromotionType.values());
        model.addAttribute("isEdit", false);
        return "admin/promotion-form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("promotionForm") PromotionForm form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("types", PromotionType.values());
            model.addAttribute("isEdit", false);
            return "admin/promotion-form";
        }
        try {
            promotionService.create(form);
            redirectAttributes.addFlashAttribute("successMessage", "Đã tạo mã khuyến mãi mới.");
            return "redirect:/admin/promotions";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("types", PromotionType.values());
            model.addAttribute("isEdit", false);
            return "admin/promotion-form";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("promotionForm", promotionService.getForm(id));
        model.addAttribute("types", PromotionType.values());
        model.addAttribute("isEdit", true);
        return "admin/promotion-form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("promotionForm") PromotionForm form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            form.setId(id);
            model.addAttribute("types", PromotionType.values());
            model.addAttribute("isEdit", true);
            return "admin/promotion-form";
        }
        try {
            promotionService.update(id, form);
            redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật mã khuyến mãi #" + id + ".");
            return "redirect:/admin/promotions";
        } catch (IllegalArgumentException ex) {
            form.setId(id);
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("types", PromotionType.values());
            model.addAttribute("isEdit", true);
            return "admin/promotion-form";
        }
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        promotionService.toggleActive(id);
        redirectAttributes.addFlashAttribute("successMessage", "Đã đổi trạng thái kích hoạt mã #" + id + ".");
        return "redirect:/admin/promotions";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            promotionService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Đã xóa mã khuyến mãi #" + id + ".");
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/promotions";
    }
}
