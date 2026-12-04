package com.motoshop.controller.api.admin;

import com.motoshop.dto.AdminStockRowDto;
import com.motoshop.dto.CursorPageDto;
import com.motoshop.model.enums.VehicleStatus;
import com.motoshop.service.AdminActionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.Map;

/**
 * RESTful API dieu chinh ton kho, gia ban va trang thai xe qua Command (chi Admin).
 */
@RestController
@RequestMapping("/api/v1/admin/stock")
public class AdminStockApiController {

    private final AdminActionService adminActionService;

    public AdminStockApiController(AdminActionService adminActionService) {
        this.adminActionService = adminActionService;
    }

    @GetMapping
    public ResponseEntity<CursorPageDto<AdminStockRowDto>> listStock(
            @RequestParam(required = false) Long cursor,
            @RequestParam(defaultValue = "20") int limit) {
        return ResponseEntity.ok(adminActionService.listStockVariantsCursor(cursor, limit));
    }

    @PatchMapping("/variants/{variantId}")
    public ResponseEntity<Map<String, String>> adjustStock(@PathVariable Long variantId,
                                                           @Valid @RequestBody AdjustStockRequest body,
                                                           Principal principal) {
        adminActionService.adjustVariantStock(variantId, body.stockQty(), principal.getName());
        return ResponseEntity.ok(Map.of(
                "message", "Đã điều chỉnh tồn kho biến thể #" + variantId + " (đã ghi nhật ký Command)."
        ));
    }

    @PatchMapping("/vehicles/{vehicleId}/price")
    public ResponseEntity<Map<String, String>> updatePrice(@PathVariable Long vehicleId,
                                                           @Valid @RequestBody UpdatePriceRequest body,
                                                           Principal principal) {
        adminActionService.updateVehiclePrice(vehicleId, body.basePrice(), principal.getName());
        return ResponseEntity.ok(Map.of(
                "message", "Đã cập nhật giá bán mẫu xe #" + vehicleId + " (đã ghi nhật ký Command)."
        ));
    }

    @PatchMapping("/vehicles/{vehicleId}/status")
    public ResponseEntity<Map<String, String>> changeStatus(@PathVariable Long vehicleId,
                                                            @Valid @RequestBody ChangeStatusRequest body,
                                                            Principal principal) {
        adminActionService.changeVehicleStatus(vehicleId, body.status(), principal.getName());
        return ResponseEntity.ok(Map.of(
                "message", "Đã đổi trạng thái mẫu xe #" + vehicleId + " sang " + body.status().getDisplayName() + "."
        ));
    }

    public record AdjustStockRequest(@Min(value = 0, message = "Số lượng tồn kho phải >= 0") int stockQty) {
    }

    public record UpdatePriceRequest(
            @NotNull(message = "Thiếu giá bán mới")
            @DecimalMin(value = "1", message = "Giá bán phải > 0") BigDecimal basePrice) {
    }

    public record ChangeStatusRequest(@NotNull(message = "Thiếu trạng thái mới") VehicleStatus status) {
    }
}
