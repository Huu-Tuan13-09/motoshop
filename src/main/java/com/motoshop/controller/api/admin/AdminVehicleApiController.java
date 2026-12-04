package com.motoshop.controller.api.admin;

import com.motoshop.dto.AdminVehicleRowDto;
import com.motoshop.dto.BrandOptionDto;
import com.motoshop.dto.CategoryOptionDto;
import com.motoshop.dto.CursorPageDto;
import com.motoshop.dto.VariantForm;
import com.motoshop.dto.VehicleForm;
import com.motoshop.dto.VehicleVariantDto;
import com.motoshop.model.enums.VehicleStatus;
import com.motoshop.model.enums.VehicleType;
import com.motoshop.service.AdminVehicleService;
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
 * RESTful API quan tri CRUD, nhan ban (Prototype), tao moi (Factory Method) va soft-delete xe.
 */
@RestController
@RequestMapping("/api/v1/admin/vehicles")
public class AdminVehicleApiController {

    private final AdminVehicleService adminVehicleService;

    public AdminVehicleApiController(AdminVehicleService adminVehicleService) {
        this.adminVehicleService = adminVehicleService;
    }

    @GetMapping
    public ResponseEntity<CursorPageDto<AdminVehicleRowDto>> listVehicles(
            @RequestParam(required = false) Long cursor,
            @RequestParam(defaultValue = "15") int limit) {
        return ResponseEntity.ok(adminVehicleService.listVehiclesCursor(cursor, limit));
    }

    @GetMapping("/options")
    public ResponseEntity<VehicleFormOptions> formOptions() {
        return ResponseEntity.ok(new VehicleFormOptions(
                adminVehicleService.getBrandOptions(),
                adminVehicleService.getCategoryOptions(),
                VehicleType.values(),
                VehicleStatus.values()
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<VehicleEditPayload> getVehicle(@PathVariable Long id) {
        return ResponseEntity.ok(new VehicleEditPayload(
                adminVehicleService.getVehicleForm(id),
                adminVehicleService.getVariants(id)
        ));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@Valid @RequestBody VehicleForm form) {
        Long id = adminVehicleService.createVehicle(form);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "id", id,
                "message", "Đã thêm mẫu xe mới thành công."
        ));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, String>> update(@PathVariable Long id,
                                                      @Valid @RequestBody VehicleForm form) {
        adminVehicleService.updateVehicle(id, form);
        return ResponseEntity.ok(Map.of("message", "Đã cập nhật mẫu xe #" + id + "."));
    }

    @PostMapping("/{id}/clone")
    public ResponseEntity<Map<String, Object>> cloneVehicle(@PathVariable Long id) {
        Long clonedId = adminVehicleService.cloneVehicle(id);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "id", clonedId,
                "message", "Đã tạo bản sao (#" + clonedId + ") ở trạng thái Nháp."
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> softDelete(@PathVariable Long id) {
        adminVehicleService.deleteVehicle(id);
        return ResponseEntity.ok(Map.of("message", "Đã xóa mềm mẫu xe #" + id + " (giữ toàn vẹn lịch sử đơn hàng)."));
    }

    @PostMapping("/{id}/variants")
    public ResponseEntity<Map<String, String>> addVariant(@PathVariable Long id,
                                                          @Valid @RequestBody VariantForm variantForm) {
        adminVehicleService.addVariant(id, variantForm);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "Đã thêm phiên bản màu mới."));
    }

    @DeleteMapping("/{id}/variants/{variantId}")
    public ResponseEntity<Map<String, String>> deleteVariant(@PathVariable Long id,
                                                             @PathVariable Long variantId) {
        adminVehicleService.deleteVariant(id, variantId);
        return ResponseEntity.ok(Map.of("message", "Đã xóa phiên bản màu."));
    }

    public record VehicleFormOptions(
            List<BrandOptionDto> brands,
            List<CategoryOptionDto> categories,
            VehicleType[] vehicleTypes,
            VehicleStatus[] statuses
    ) {
    }

    public record VehicleEditPayload(
            VehicleForm vehicle,
            List<VehicleVariantDto> variants
    ) {
    }
}
