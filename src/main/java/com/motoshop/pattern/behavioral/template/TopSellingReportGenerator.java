package com.motoshop.pattern.behavioral.template;

import com.motoshop.model.entity.OrderItem;
import com.motoshop.model.entity.Vehicle;
import com.motoshop.model.enums.OrderStatus;
import com.motoshop.repository.OrderItemRepository;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ConcreteClass trong Template Method: thong ke cac mau xe ban chay nhat.
 */
@Component
public class TopSellingReportGenerator extends AbstractReportGenerator<OrderItem> {

    public static final String REPORT_KEY = "top-selling";

    private final OrderItemRepository orderItemRepository;

    public TopSellingReportGenerator(OrderItemRepository orderItemRepository) {
        this.orderItemRepository = orderItemRepository;
    }

    @Override
    protected List<OrderItem> fetchData() {
        return orderItemRepository.findAllWithDetailsForReport();
    }

    @Override
    protected ReportBody aggregate(List<OrderItem> rawData) {
        Map<Long, SalesAccumulator> grouped = new HashMap<>();

        for (OrderItem item : rawData) {
            if (item.getOrder() != null && item.getOrder().getStatus() == OrderStatus.CANCELLED) {
                continue;
            }
            Vehicle vehicle = item.getVariant() != null ? item.getVariant().getVehicle() : null;
            if (vehicle == null) {
                continue;
            }
            int qty = item.getQuantity() != null ? item.getQuantity() : 0;
            BigDecimal unitPrice = item.getUnitPrice() != null ? item.getUnitPrice() : BigDecimal.ZERO;
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(qty));

            SalesAccumulator acc = grouped.computeIfAbsent(
                    vehicle.getId(),
                    id -> new SalesAccumulator(
                            vehicle.getName(),
                            vehicle.getBrand() != null ? vehicle.getBrand().getName() : ""
                    )
            );
            acc.quantitySold += qty;
            acc.revenue = acc.revenue.add(lineTotal);
        }

        List<SalesAccumulator> ranked = grouped.values().stream()
                .sorted(Comparator.comparingInt((SalesAccumulator s) -> s.quantitySold).reversed()
                        .thenComparing(s -> s.revenue, Comparator.reverseOrder()))
                .toList();

        List<List<String>> rows = new ArrayList<>();
        int totalQtySold = 0;
        BigDecimal totalRevenue = BigDecimal.ZERO;
        for (int i = 0; i < ranked.size(); i++) {
            SalesAccumulator acc = ranked.get(i);
            totalQtySold += acc.quantitySold;
            totalRevenue = totalRevenue.add(acc.revenue);
            rows.add(List.of(
                    String.valueOf(i + 1),
                    acc.vehicleName,
                    acc.brandName,
                    String.valueOf(acc.quantitySold),
                    formatMoney(acc.revenue)
            ));
        }

        List<String> columns = List.of("Hạng", "Mẫu xe", "Hãng", "Số lượng bán", "Doanh thu dòng xe");
        List<ReportResult.SummaryMetric> metrics = List.of(
                new ReportResult.SummaryMetric("Số mẫu xe có doanh số", String.valueOf(ranked.size())),
                new ReportResult.SummaryMetric("Tổng số xe đã bán", String.valueOf(totalQtySold)),
                new ReportResult.SummaryMetric("Tổng doanh thu từ xe", formatMoney(totalRevenue))
        );
        return new ReportBody(columns, rows, metrics);
    }

    @Override
    protected String addHeader() {
        return "Xếp hạng các mẫu xe bán chạy theo số lượng bán (không tính đơn đã hủy)";
    }

    @Override
    protected ReportResult format(String headerNote, ReportBody body) {
        return buildReportResult(REPORT_KEY, "Báo cáo xe bán chạy", headerNote, body);
    }

    private static class SalesAccumulator {
        final String vehicleName;
        final String brandName;
        int quantitySold;
        BigDecimal revenue = BigDecimal.ZERO;

        SalesAccumulator(String vehicleName, String brandName) {
            this.vehicleName = vehicleName;
            this.brandName = brandName;
        }
    }
}
