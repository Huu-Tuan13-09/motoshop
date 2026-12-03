package com.motoshop.controller.web;

import com.motoshop.dto.VehicleFilterDto;
import com.motoshop.model.enums.VehicleType;
import com.motoshop.service.VehicleCatalogService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;

/**
 * Controller danh muc xe, loc/tim kiem va chi tiet xe.
 */
@Controller
@RequestMapping("/vehicles")
public class CatalogController {

    private final VehicleCatalogService vehicleCatalogService;

    public CatalogController(VehicleCatalogService vehicleCatalogService) {
        this.vehicleCatalogService = vehicleCatalogService;
    }

    @GetMapping
    public String listVehicles(@RequestParam(required = false) String keyword,
                               @RequestParam(required = false) VehicleType vehicleType,
                               @RequestParam(required = false) Long brandId,
                               @RequestParam(required = false) Long categoryId,
                               @RequestParam(required = false) BigDecimal minPrice,
                               @RequestParam(required = false) BigDecimal maxPrice,
                               @RequestParam(required = false) Integer minCc,
                               @RequestParam(required = false) Integer maxCc,
                               @RequestParam(required = false) String color,
                               @RequestParam(defaultValue = "0") int page,
                               Model model) {
        VehicleFilterDto filter = new VehicleFilterDto(
                keyword, vehicleType, brandId, categoryId,
                minPrice, maxPrice, minCc, maxCc, color
        );

        model.addAttribute("filter", filter);
        model.addAttribute("pageResult", vehicleCatalogService.searchVehicles(filter, page, 6));
        model.addAttribute("categoryTree", vehicleCatalogService.getCategoryTree());
        model.addAttribute("brands", vehicleCatalogService.getAllBrands());
        model.addAttribute("colors", vehicleCatalogService.getAvailableColors());
        model.addAttribute("vehicleTypes", VehicleType.values());
        return "web/vehicles";
    }

    @GetMapping("/{id}")
    public String vehicleDetail(@PathVariable Long id, Model model) {
        model.addAttribute("vehicle", vehicleCatalogService.getVehicleDetail(id));
        return "web/vehicle-detail";
    }
}
