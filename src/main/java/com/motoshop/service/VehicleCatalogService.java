package com.motoshop.service;

import com.motoshop.dto.BrandOptionDto;
import com.motoshop.dto.CursorPageDto;
import com.motoshop.dto.PageResultDto;
import com.motoshop.dto.VehicleDetailDto;
import com.motoshop.dto.VehicleFilterDto;
import com.motoshop.dto.VehicleSummaryDto;
import com.motoshop.pattern.structural.composite.CategoryComponent;

import java.util.List;

/**
 * Dich vu tra cuu danh muc va chi tiet xe (Subject interface cho Proxy pattern).
 */
public interface VehicleCatalogService {

    PageResultDto<VehicleSummaryDto> searchVehicles(VehicleFilterDto filter, int page, int size);

    CursorPageDto<VehicleSummaryDto> searchVehiclesCursor(VehicleFilterDto filter, Long cursor, int limit);

    VehicleDetailDto getVehicleDetail(Long id);

    List<VehicleDetailDto> getVehiclesForComparison(List<Long> ids);

    CategoryComponent getCategoryTree();

    List<BrandOptionDto> getAllBrands();

    List<String> getAvailableColors();
}
