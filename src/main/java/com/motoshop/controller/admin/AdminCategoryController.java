package com.motoshop.controller.admin;

import com.motoshop.dto.CategoryForm;
import com.motoshop.service.AdminCategoryService;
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
 * Controller quan tri danh muc xe dang cay (chi Admin).
 */
@Controller
@RequestMapping("/admin/categories")
public class AdminCategoryController {

    private final AdminCategoryService categoryService;

    public AdminCategoryController(AdminCategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public String listCategories(Model model) {
        model.addAttribute("categories", categoryService.listAll());
        return "admin/categories";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("categoryForm", new CategoryForm());
        model.addAttribute("parentOptions", categoryService.listParentOptions(null));
        model.addAttribute("isEdit", false);
        return "admin/category-form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("categoryForm") CategoryForm form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("parentOptions", categoryService.listParentOptions(null));
            model.addAttribute("isEdit", false);
            return "admin/category-form";
        }
        try {
            categoryService.create(form);
            redirectAttributes.addFlashAttribute("successMessage", "Đã thêm danh mục mới thành công.");
            return "redirect:/admin/categories";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("parentOptions", categoryService.listParentOptions(null));
            model.addAttribute("isEdit", false);
            return "admin/category-form";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("categoryForm", categoryService.getForm(id));
        model.addAttribute("parentOptions", categoryService.listParentOptions(id));
        model.addAttribute("isEdit", true);
        return "admin/category-form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("categoryForm") CategoryForm form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            form.setId(id);
            model.addAttribute("parentOptions", categoryService.listParentOptions(id));
            model.addAttribute("isEdit", true);
            return "admin/category-form";
        }
        try {
            categoryService.update(id, form);
            redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật danh mục #" + id + ".");
            return "redirect:/admin/categories";
        } catch (IllegalArgumentException ex) {
            form.setId(id);
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("parentOptions", categoryService.listParentOptions(id));
            model.addAttribute("isEdit", true);
            return "admin/category-form";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            categoryService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Đã xóa danh mục #" + id + ".");
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/categories";
    }
}
