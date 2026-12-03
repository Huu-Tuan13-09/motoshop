package com.motoshop.pattern.behavioral.template;

import com.motoshop.model.entity.Vehicle;
import com.motoshop.model.entity.VehicleVariant;
import com.motoshop.pattern.behavioral.observer.InventoryListener;
import com.motoshop.repository.VehicleVariantRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * ConcreteClass trong Template Method: bao cao ton kho va gia tri hang ton theo phien ban xe.
 */
@Component
public class InventoryReportGenerator extends AbstractReportGenerator<VehicleVariant> {

    public static final String REPORT_KEY = "inventory";

    private final VehicleVariantRepository variantRepository;

    public InventoryReportGenerator(VehicleVariantRepository variantRepository) {
        this.variantRepository = variantRepository;
    }

    @Override
    protected List<VehicleVariant> fetchData() {
        return variantRepository.findAll(Sort.by(Sort.Direction.ASC, "stockQty", "id"));
    }

    @Override
    protected ReportBody aggregate(List<VehicleVariant> rawData) {
        List<List<String>> rows = new ArrayList<>();
        int totalUnits = 0;
        int lowStockCount = 0;
        BigDecimal totalInventoryValue = BigDecimal.ZERO;

        for (VehicleVariant variant : rawData) {
            Vehicle vehicle = variant.getVehicle();
            BigDecimal basePrice = vehicle != null && vehicle.getBasePrice() != null ? vehicle.getBasePrice() : BigDecimal.ZERO;
            BigDecimal adjustment = variant.getPriceAdjustment() != null ? variant.getPriceAdjustment() : BigDecimal.ZERO;
            BigDecimal unitPrice = basePrice.add(adjustment);
            int qty = variant.getStockQty() != null ? variant.getStockQty() : 0;
            BigDecimal lineValue = unitPrice.multiply(BigDecimal.valueOf(qty));

            totalUnits += qty;
            totalInventoryValue = totalInventoryValue.add(lineValue);
            boolean lowStock = qty <= InventoryListener.LOW_STOCK_THRESHOLD;
            if (lowStock) {
                lowStockCount++;
            }

            rows.add(List.of(
                    variant.getSku(),
                    vehicle != null ? vehicle.getName() : "",
                    variant.getColorName(),
                    formatMoney(unitPrice),
                    String.valueOf(qty),
                    formatMoney(lineValue),
                    lowStock ? "Cần nhập thêm" : "Ổn định"
            ));
        }

        List<String> columns = List.of(
                "SKU", "Mẫu xe", "Màu sắc", "Đơn giá", "Tồn kho", "Giá trị tồn", "Tình trạng"
        );
        List<ReportResult.SummaryMetric> metrics = List.of(
                new ReportResult.SummaryMetric("Số phiên bản màu", String.valueOf(rawData.size())),
                new ReportResult.SummaryMetric("Tổng số xe trong kho", String.valueOf(totalUnits)),
                new ReportResult.SummaryMetric("Phiên bản tồn thấp (<= " + InventoryListener.LOW_STOCK_THRESHOLD + ")", String.valueOf(lowStockCount)),
                new ReportResult.SummaryMetric("Tổng giá trị hàng tồn", formatMoney(totalInventoryValue))
        );
        return new ReportBody(columns, rows, metrics);
    }

    @Override
    protected String addHeader() {
        return "Thống kê số lượng tồn kho từng phiên bản màu (sắp xếp theo mức tồn tăng dần)";
    }

    @Override
    protected ReportResult format(String headerNote, ReportBody body) {
        return buildReportResult(REPORT_KEY, "Báo cáo tồn kho xe máy", headerNote, body);
    }
}
