package com.motoshop.pattern.behavioral.command;

import com.motoshop.exception.ResourceNotFoundException;
import com.motoshop.model.entity.Vehicle;
import com.motoshop.pattern.structural.proxy.CachedVehicleCatalogProxy;
import com.motoshop.repository.VehicleRepository;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * ConcreteCommand cap nhat gia niem yet mau xe va ho tro hoan tac ve gia cu.
 */
public class UpdatePriceCommand extends AbstractAdminCommand {

    public static final String COMMAND_TYPE = "UPDATE_PRICE";

    private final VehicleRepository vehicleRepository;
    private final CachedVehicleCatalogProxy catalogProxy;
    private final Long vehicleId;
    private final BigDecimal newPrice;
    private BigDecimal oldPrice;
    private String vehicleName;

    public UpdatePriceCommand(VehicleRepository vehicleRepository,
                              CachedVehicleCatalogProxy catalogProxy,
                              Long vehicleId,
                              BigDecimal newPrice) {
        this(vehicleRepository, catalogProxy, vehicleId, null, newPrice, null);
    }

    UpdatePriceCommand(VehicleRepository vehicleRepository,
                       CachedVehicleCatalogProxy catalogProxy,
                       Long vehicleId,
                       BigDecimal oldPrice,
                       BigDecimal newPrice,
                       String vehicleName) {
        if (newPrice == null || newPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Giá bán mới phải lớn hơn 0.");
        }
        this.vehicleRepository = vehicleRepository;
        this.catalogProxy = catalogProxy;
        this.vehicleId = vehicleId;
        this.oldPrice = oldPrice;
        this.newPrice = newPrice;
        this.vehicleName = vehicleName;
    }

    @Override
    public void execute() {
        Vehicle vehicle = findVehicle();
        if (oldPrice == null) {
            oldPrice = vehicle.getBasePrice();
        }
        vehicleName = vehicle.getName();

        vehicle.setBasePrice(newPrice);
        vehicleRepository.save(vehicle);
        if (catalogProxy != null) {
            catalogProxy.evictAll();
        }

        recordPayloads(
                new CommandPayload(vehicleId, vehicleName, oldPrice, null, null),
                new CommandPayload(vehicleId, vehicleName, newPrice, null, null)
        );
    }

    @Override
    public void undo() {
        if (oldPrice == null) {
            throw new IllegalStateException("Chưa có giá cũ để hoàn tác lệnh cập nhật giá.");
        }
        Vehicle vehicle = findVehicle();
        vehicleName = vehicle.getName();
        vehicle.setBasePrice(oldPrice);
        vehicleRepository.save(vehicle);
        if (catalogProxy != null) {
            catalogProxy.evictAll();
        }
    }

    @Override
    public String describe() {
        String label = vehicleName != null ? vehicleName : ("Xe #" + vehicleId);
        return "Cập nhật giá " + label + ": " + formatCurrency(oldPrice) + " -> " + formatCurrency(newPrice);
    }

    @Override
    public String getCommandType() {
        return COMMAND_TYPE;
    }

    private Vehicle findVehicle() {
        return vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy mẫu xe #" + vehicleId));
    }

    private String formatCurrency(BigDecimal value) {
        if (value == null) {
            return "?";
        }
        return NumberFormat.getInstance(new Locale("vi", "VN")).format(value) + " ₫";
    }
}
