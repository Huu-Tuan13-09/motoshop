package com.motoshop.controller.api.admin;

import com.motoshop.dto.PromotionDto;
import com.motoshop.dto.PromotionForm;
import com.motoshop.model.enums.PromotionType;
import com.motoshop.service.AdminPromotionService;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * RESTful API quan tri ma khuyen mai (chi Admin).
 */
@RestController
@RequestMapping("/api/v1/admin/promotions")
public class AdminPromotionApiController {

    private final AdminPromotionService promotionService;

    public AdminPromotionApiController(AdminPromotionService promotionService) {
        this.promotionService = promotionService;
    }

    @GetMapping
    public ResponseEntity<PromotionListResponse> list() {
        return ResponseEntity.ok(new PromotionListResponse(
                promotionService.listAll(),
                PromotionType.values()
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PromotionForm> getOne(@PathVariable Long id) {
        return ResponseEntity.ok(promotionService.getForm(id));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@Valid @RequestBody PromotionForm form) {
        Long id = promotionService.create(form);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "id", id,
                "message", "Đã tạo mã khuyến mãi mới."
        ));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, String>> update(@PathVariable Long id,
                                                      @Valid @RequestBody PromotionForm form) {
        promotionService.update(id, form);
        return ResponseEntity.ok(Map.of("message", "Đã cập nhật mã khuyến mãi #" + id + "."));
    }

    @PostMapping("/{id}/toggle")
    public ResponseEntity<Map<String, String>> toggle(@PathVariable Long id) {
        promotionService.toggleActive(id);
        return ResponseEntity.ok(Map.of("message", "Đã đổi trạng thái kích hoạt mã #" + id + "."));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable Long id) {
        promotionService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Đã xóa mã khuyến mãi #" + id + "."));
    }

    public record PromotionListResponse(List<PromotionDto> promotions, PromotionType[] types) {
    }
}
