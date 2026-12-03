package com.motoshop.pattern.behavioral.command;

import com.motoshop.exception.ResourceNotFoundException;
import com.motoshop.model.entity.VehicleVariant;
import com.motoshop.pattern.structural.proxy.CachedVehicleCatalogProxy;
import com.motoshop.repository.VehicleVariantRepository;

/**
 * ConcreteCommand dieu chinh so luong ton kho phien ban xe va ho tro hoan tac.
 */
public class AdjustStockCommand extends AbstractAdminCommand {

    public static final String COMMAND_TYPE = "ADJUST_STOCK";

    private final VehicleVariantRepository variantRepository;
    private final CachedVehicleCatalogProxy catalogProxy;
    private final Long variantId;
    private final int newStockQty;
    private Integer oldStockQty;
    private String variantLabel;

    public AdjustStockCommand(VehicleVariantRepository variantRepository,
                              CachedVehicleCatalogProxy catalogProxy,
                              Long variantId,
                              int newStockQty) {
        this(variantRepository, catalogProxy, variantId, null, newStockQty, null);
    }

    AdjustStockCommand(VehicleVariantRepository variantRepository,
                       CachedVehicleCatalogProxy catalogProxy,
                       Long variantId,
                       Integer oldStockQty,
                       int newStockQty,
                       String variantLabel) {
        if (newStockQty < 0) {
            throw new IllegalArgumentException("Số lượng tồn kho không được âm.");
        }
        this.variantRepository = variantRepository;
        this.catalogProxy = catalogProxy;
        this.variantId = variantId;
        this.oldStockQty = oldStockQty;
        this.newStockQty = newStockQty;
        this.variantLabel = variantLabel;
    }

    @Override
    public void execute() {
        VehicleVariant variant = findVariant();
        if (oldStockQty == null) {
            oldStockQty = variant.getStockQty() != null ? variant.getStockQty() : 0;
        }
        variantLabel = buildLabel(variant);

        variant.setStockQty(newStockQty);
        variantRepository.save(variant);
        if (catalogProxy != null) {
            catalogProxy.evictAll();
        }

        recordPayloads(
                new CommandPayload(variantId, variantLabel, null, oldStockQty, null),
                new CommandPayload(variantId, variantLabel, null, newStockQty, null)
        );
    }

    @Override
    public void undo() {
        if (oldStockQty == null) {
            throw new IllegalStateException("Chưa có tồn kho cũ để hoàn tác.");
        }
        VehicleVariant variant = findVariant();
        variantLabel = buildLabel(variant);
        variant.setStockQty(oldStockQty);
        variantRepository.save(variant);
        if (catalogProxy != null) {
            catalogProxy.evictAll();
        }
    }

    @Override
    public String describe() {
        String label = variantLabel != null ? variantLabel : ("Biến thể #" + variantId);
        return "Điều chỉnh tồn kho " + label + ": " + (oldStockQty != null ? oldStockQty : "?") + " -> " + newStockQty;
    }

    @Override
    public String getCommandType() {
        return COMMAND_TYPE;
    }

    private VehicleVariant findVariant() {
        return variantRepository.findById(variantId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiên bản xe #" + variantId));
    }

    private String buildLabel(VehicleVariant variant) {
        String vehicleName = variant.getVehicle() != null ? variant.getVehicle().getName() : "Xe";
        return vehicleName + " - " + variant.getColorName() + " (" + variant.getSku() + ")";
    }
}
