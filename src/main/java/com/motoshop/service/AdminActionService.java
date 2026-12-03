package com.motoshop.service;

import com.motoshop.dto.AdminActionLogDto;
import com.motoshop.dto.AdminStockRowDto;
import com.motoshop.model.enums.VehicleStatus;

import java.math.BigDecimal;
import java.util.List;

/**
 * Nghiep vu thuc thi cac lenh quan tri (gia, kho, trang thai xe) qua Command va hoan tac.
 */
public interface AdminActionService {

    List<AdminStockRowDto> listStockVariants();

    void updateVehiclePrice(Long vehicleId, BigDecimal newPrice, String adminEmail);

    void adjustVariantStock(Long variantId, int newStockQty, String adminEmail);

    void changeVehicleStatus(Long vehicleId, VehicleStatus newStatus, String adminEmail);

    List<AdminActionLogDto> listActionLogs();

    String undoLatestAction();

    String undoActionById(Long logId);
}
