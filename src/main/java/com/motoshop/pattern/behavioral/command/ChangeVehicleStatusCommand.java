package com.motoshop.pattern.behavioral.command;

import com.motoshop.exception.ResourceNotFoundException;
import com.motoshop.model.entity.Vehicle;
import com.motoshop.model.enums.VehicleStatus;
import com.motoshop.pattern.structural.proxy.CachedVehicleCatalogProxy;
import com.motoshop.repository.VehicleRepository;

/**
 * ConcreteCommand doi trang thai hien thi mau xe (ACTIVE/HIDDEN/DRAFT) va ho tro hoan tac.
 */
public class ChangeVehicleStatusCommand extends AbstractAdminCommand {

    public static final String COMMAND_TYPE = "CHANGE_VEHICLE_STATUS";

    private final VehicleRepository vehicleRepository;
    private final CachedVehicleCatalogProxy catalogProxy;
    private final Long vehicleId;
    private final VehicleStatus newStatus;
    private VehicleStatus oldStatus;
    private String vehicleName;

    public ChangeVehicleStatusCommand(VehicleRepository vehicleRepository,
                                      CachedVehicleCatalogProxy catalogProxy,
                                      Long vehicleId,
                                      VehicleStatus newStatus) {
        this(vehicleRepository, catalogProxy, vehicleId, null, newStatus, null);
    }

    ChangeVehicleStatusCommand(VehicleRepository vehicleRepository,
                               CachedVehicleCatalogProxy catalogProxy,
                               Long vehicleId,
                               VehicleStatus oldStatus,
                               VehicleStatus newStatus,
                               String vehicleName) {
        if (newStatus == null) {
            throw new IllegalArgumentException("Trạng thái xe mới không được để trống.");
        }
        this.vehicleRepository = vehicleRepository;
        this.catalogProxy = catalogProxy;
        this.vehicleId = vehicleId;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.vehicleName = vehicleName;
    }

    @Override
    public void execute() {
        Vehicle vehicle = findVehicle();
        if (oldStatus == null) {
            oldStatus = vehicle.getStatus();
        }
        vehicleName = vehicle.getName();

        vehicle.setStatus(newStatus);
        vehicleRepository.save(vehicle);
        if (catalogProxy != null) {
            catalogProxy.evictAll();
        }

        recordPayloads(
                new CommandPayload(vehicleId, vehicleName, null, null, oldStatus.name()),
                new CommandPayload(vehicleId, vehicleName, null, null, newStatus.name())
        );
    }

    @Override
    public void undo() {
        if (oldStatus == null) {
            throw new IllegalStateException("Chưa có trạng thái cũ để hoàn tác.");
        }
        Vehicle vehicle = findVehicle();
        vehicleName = vehicle.getName();
        vehicle.setStatus(oldStatus);
        vehicleRepository.save(vehicle);
        if (catalogProxy != null) {
            catalogProxy.evictAll();
        }
    }

    @Override
    public String describe() {
        String label = vehicleName != null ? vehicleName : ("Xe #" + vehicleId);
        String oldLabel = oldStatus != null ? oldStatus.getDisplayName() : "?";
        return "Đổi trạng thái " + label + ": " + oldLabel + " -> " + newStatus.getDisplayName();
    }

    @Override
    public String getCommandType() {
        return COMMAND_TYPE;
    }

    private Vehicle findVehicle() {
        return vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy mẫu xe #" + vehicleId));
    }
}
