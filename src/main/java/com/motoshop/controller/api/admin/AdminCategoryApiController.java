package com.motoshop.controller.api.admin;

import com.motoshop.dto.CategoryDto;
import com.motoshop.dto.CategoryForm;
import com.motoshop.dto.CategoryOptionDto;
import com.motoshop.service.AdminCategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * RESTful API quan tri danh muc xe (chi Admin).
 */
@RestController
@RequestMapping("/api/v1/admin/categories")
public class AdminCategoryApiController {

    private final AdminCategoryService categoryService;

    public AdminCategoryApiController(AdminCategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public ResponseEntity<List<CategoryDto>> listAll() {
        return ResponseEntity.ok(categoryService.listAll());
    }

    @GetMapping("/parents")
    public ResponseEntity<List<CategoryOptionDto>> listParents(@RequestParam(required = false) Long excludeId) {
        return ResponseEntity.ok(categoryService.listParentOptions(excludeId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryForm> getOne(@PathVariable Long id) {
        return ResponseEntity.ok(categoryService.getForm(id));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@Valid @RequestBody CategoryForm form) {
        Long id = categoryService.create(form);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "id", id,
                "message", "Đã thêm danh mục mới thành công."
        ));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, String>> update(@PathVariable Long id,
                                                      @Valid @RequestBody CategoryForm form) {
        categoryService.update(id, form);
        return ResponseEntity.ok(Map.of("message", "Đã cập nhật danh mục #" + id + "."));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Đã xóa danh mục #" + id + "."));
    }
}
