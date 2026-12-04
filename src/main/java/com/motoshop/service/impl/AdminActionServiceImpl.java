package com.motoshop.service.impl;

import com.motoshop.dto.AdminActionLogDto;
import com.motoshop.dto.AdminStockRowDto;
import com.motoshop.dto.CursorPageDto;
import com.motoshop.model.entity.AdminActionLog;
import com.motoshop.model.entity.Vehicle;
import com.motoshop.model.entity.VehicleVariant;
import com.motoshop.model.enums.VehicleStatus;
import com.motoshop.pattern.behavioral.command.AdjustStockCommand;
import com.motoshop.pattern.behavioral.command.AdminCommandInvoker;
import com.motoshop.pattern.behavioral.command.ChangeVehicleStatusCommand;
import com.motoshop.pattern.behavioral.command.UpdatePriceCommand;
import com.motoshop.pattern.behavioral.observer.InventoryListener;
import com.motoshop.pattern.structural.proxy.CachedVehicleCatalogProxy;
import com.motoshop.repository.AdminActionLogRepository;
import com.motoshop.repository.VehicleRepository;
import com.motoshop.repository.VehicleVariantRepository;
import com.motoshop.service.AdminActionService;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Cai dat nghiep vu ton kho nhanh va nhat ky thao tac Admin qua AdminCommandInvoker + Cursor Pagination.
 */
@Service
public class AdminActionServiceImpl implements AdminActionService {

    private final AdminCommandInvoker commandInvoker;
    private final AdminActionLogRepository actionLogRepository;
    private final VehicleRepository vehicleRepository;
    private final VehicleVariantRepository variantRepository;
    private final CachedVehicleCatalogProxy catalogProxy;

    public AdminActionServiceImpl(AdminCommandInvoker commandInvoker,
                                  AdminActionLogRepository actionLogRepository,
                                  VehicleRepository vehicleRepository,
                                  VehicleVariantRepository variantRepository,
                                  CachedVehicleCatalogProxy catalogProxy) {
        this.commandInvoker = commandInvoker;
        this.actionLogRepository = actionLogRepository;
        this.vehicleRepository = vehicleRepository;
        this.variantRepository = variantRepository;
        this.catalogProxy = catalogProxy;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminStockRowDto> listStockVariants() {
        return variantRepository.findAllWithVehicleForReport()
                .stream()
                .map(this::toStockRow)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CursorPageDto<AdminStockRowDto> listStockVariantsCursor(Long cursor, int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 50));
        List<AdminStockRowDto> fetched = variantRepository
                .findCursorWithVehicle(cursor, PageRequest.of(0, safeLimit + 1))
                .stream()
                .map(this::toStockRow)
                .toList();
        return CursorPageDto.of(fetched, safeLimit, AdminStockRowDto::variantId);
    }

    @Override
    @Transactional
    public void updateVehiclePrice(Long vehicleId, BigDecimal newPrice, String adminEmail) {
        commandInvoker.execute(
                new UpdatePriceCommand(vehicleRepository, catalogProxy, vehicleId, newPrice),
                adminEmail
        );
    }

    @Override
    @Transactional
    public void adjustVariantStock(Long variantId, int newStockQty, String adminEmail) {
        commandInvoker.execute(
                new AdjustStockCommand(variantRepository, catalogProxy, variantId, newStockQty),
                adminEmail
        );
    }

    @Override
    @Transactional
    public void changeVehicleStatus(Long vehicleId, VehicleStatus newStatus, String adminEmail) {
        commandInvoker.execute(
                new ChangeVehicleStatusCommand(vehicleRepository, catalogProxy, vehicleId, newStatus),
                adminEmail
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminActionLogDto> listActionLogs() {
        return actionLogRepository.findAllByOrderByExecutedAtDescIdDesc()
                .stream()
                .map(this::toLogDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CursorPageDto<AdminActionLogDto> listActionLogsCursor(Long cursor, int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 50));
        List<AdminActionLogDto> fetched = actionLogRepository
                .findCursorWithAdmin(cursor, PageRequest.of(0, safeLimit + 1))
                .stream()
                .map(this::toLogDto)
                .toList();
        return CursorPageDto.of(fetched, safeLimit, AdminActionLogDto::id);
    }

    @Override
    @Transactional
    public String undoLatestAction() {
        AdminActionLog undone = commandInvoker.undoLatest();
        return commandInvoker.describeLog(undone);
    }

    @Override
    @Transactional
    public String undoActionById(Long logId) {
        AdminActionLog undone = commandInvoker.undoById(logId);
        return commandInvoker.describeLog(undone);
    }

    private AdminStockRowDto toStockRow(VehicleVariant vv) {
        Vehicle v = vv.getVehicle();
        int qty = vv.getStockQty() != null ? vv.getStockQty() : 0;
        return new AdminStockRowDto(
                vv.getId(),
                v.getId(),
                v.getName(),
                vv.getSku(),
                vv.getColorName(),
                v.getBasePrice(),
                vv.getPriceAdjustment(),
                qty,
                v.getStatus(),
                v.getStatus().getDisplayName(),
                qty <= InventoryListener.LOW_STOCK_THRESHOLD
        );
    }

    private AdminActionLogDto toLogDto(AdminActionLog log) {
        return new AdminActionLogDto(
                log.getId(),
                log.getAdmin().getEmail(),
                log.getAdmin().getFullName(),
                log.getCommandType(),
                commandInvoker.describeLog(log),
                log.getPayloadBefore(),
                log.getPayloadAfter(),
                log.getExecutedAt(),
                log.isUndone()
        );
    }
}
