package com.motoshop.service;

import com.motoshop.dto.AdminVehicleRowDto;
import com.motoshop.dto.BrandOptionDto;
import com.motoshop.dto.CategoryOptionDto;
import com.motoshop.dto.CursorPageDto;
import com.motoshop.dto.VariantForm;
import com.motoshop.dto.VehicleForm;
import com.motoshop.dto.VehicleVariantDto;
import java.util.List;

/**
 * Nghiep vu quan tri CRUD, soft-delete va nhan ban xe may.
 */
public interface AdminVehicleService {

    List<AdminVehicleRowDto> listAllVehicles();

    CursorPageDto<AdminVehicleRowDto> listVehiclesCursor(Long cursor, int limit);

    VehicleForm getVehicleForm(Long id);

    Long createVehicle(VehicleForm form);

    void updateVehicle(Long id, VehicleForm form);

    Long cloneVehicle(Long id);

    void deleteVehicle(Long id);

    void addVariant(Long vehicleId, VariantForm form);

    void deleteVariant(Long vehicleId, Long variantId);

    List<VehicleVariantDto> getVariants(Long vehicleId);

    List<BrandOptionDto> getBrandOptions();

    List<CategoryOptionDto> getCategoryOptions();
}
