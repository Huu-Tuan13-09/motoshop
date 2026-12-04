package com.motoshop.controller.api;

import com.motoshop.dto.BrandOptionDto;
import com.motoshop.dto.CursorPageDto;
import com.motoshop.dto.VehicleDetailDto;
import com.motoshop.dto.VehicleFilterDto;
import com.motoshop.dto.VehicleSummaryDto;
import com.motoshop.model.enums.VehicleType;
import com.motoshop.pattern.structural.composite.CategoryComponent;
import com.motoshop.service.VehicleCatalogService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

/**
 * RESTful API danh muc xe voi Cursor Pagination va Cache Proxy.
 */
@RestController
@RequestMapping("/api/v1/vehicles")
public class CatalogApiController {

    private final VehicleCatalogService vehicleCatalogService;

    public CatalogApiController(VehicleCatalogService vehicleCatalogService) {
        this.vehicleCatalogService = vehicleCatalogService;
    }

    @GetMapping
    public ResponseEntity<CursorPageDto<VehicleSummaryDto>> listVehicles(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) VehicleType vehicleType,
            @RequestParam(required = false) Long brandId,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Integer minCc,
            @RequestParam(required = false) Integer maxCc,
            @RequestParam(required = false) String color,
            @RequestParam(required = false) Long cursor,
            @RequestParam(defaultValue = "9") int limit) {
        VehicleFilterDto filter = new VehicleFilterDto(
                keyword, vehicleType, brandId, categoryId,
                minPrice, maxPrice, minCc, maxCc, color
        );
        return ResponseEntity.ok(vehicleCatalogService.searchVehiclesCursor(filter, cursor, limit));
    }

    @GetMapping("/filters")
    public ResponseEntity<CatalogFiltersResponse> getFilters() {
        return ResponseEntity.ok(new CatalogFiltersResponse(
                vehicleCatalogService.getCategoryTree(),
                vehicleCatalogService.getAllBrands(),
                vehicleCatalogService.getAvailableColors(),
                VehicleType.values()
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<VehicleDetailDto> getVehicleDetail(@PathVariable Long id) {
        return ResponseEntity.ok(vehicleCatalogService.getVehicleDetail(id));
    }

    public record CatalogFiltersResponse(
            CategoryComponent categoryTree,
            List<BrandOptionDto> brands,
            List<String> colors,
            VehicleType[] vehicleTypes
    ) {
    }
}
