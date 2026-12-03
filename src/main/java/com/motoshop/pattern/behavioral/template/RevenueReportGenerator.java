package com.motoshop.pattern.behavioral.template;

import com.motoshop.model.entity.Order;
import com.motoshop.model.enums.OrderStatus;
import com.motoshop.repository.OrderRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * ConcreteClass trong Template Method: bao cao doanh thu va tien coc theo don hang.
 */
@Component
public class RevenueReportGenerator extends AbstractReportGenerator<Order> {

    public static final String REPORT_KEY = "revenue";
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final OrderRepository orderRepository;

    public RevenueReportGenerator(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    protected List<Order> fetchData() {
        return orderRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    @Override
    protected ReportBody aggregate(List<Order> rawData) {
        List<List<String>> rows = new ArrayList<>();
        BigDecimal totalRevenue = BigDecimal.ZERO;
        BigDecimal totalDeposit = BigDecimal.ZERO;
        int validOrderCount = 0;
        int cancelledCount = 0;

        for (Order order : rawData) {
            if (order.getStatus() == OrderStatus.CANCELLED) {
                cancelledCount++;
            } else {
                validOrderCount++;
                totalRevenue = totalRevenue.add(order.getTotalPrice() != null ? order.getTotalPrice() : BigDecimal.ZERO);
                totalDeposit = totalDeposit.add(order.getDepositAmount() != null ? order.getDepositAmount() : BigDecimal.ZERO);
            }
            rows.add(List.of(
                    "#" + order.getId(),
                    order.getUser() != null ? order.getUser().getFullName() : "",
                    order.getCreatedAt() != null ? order.getCreatedAt().format(DATE_FMT) : "",
                    order.getStatus().getDisplayName(),
                    order.getPaymentMethod() != null ? order.getPaymentMethod().getDisplayName() : "",
                    formatMoney(order.getDepositAmount()),
                    formatMoney(order.getTotalPrice())
            ));
        }

        List<String> columns = List.of(
                "Mã đơn", "Khách hàng", "Thời gian tạo", "Trạng thái", "Thanh toán", "Tiền cọc", "Tổng giá trị"
        );
        List<ReportResult.SummaryMetric> metrics = List.of(
                new ReportResult.SummaryMetric("Đơn hợp lệ", String.valueOf(validOrderCount)),
                new ReportResult.SummaryMetric("Đơn đã hủy", String.valueOf(cancelledCount)),
                new ReportResult.SummaryMetric("Tổng tiền cọc (không tính đơn hủy)", formatMoney(totalDeposit)),
                new ReportResult.SummaryMetric("Tổng doanh thu (không tính đơn hủy)", formatMoney(totalRevenue))
        );
        return new ReportBody(columns, rows, metrics);
    }

    @Override
    protected String addHeader() {
        return "Tổng hợp doanh thu & đặt cọc các đơn hàng (loại trừ đơn đã hủy khỏi tổng cộng)";
    }

    @Override
    protected ReportResult format(String headerNote, ReportBody body) {
        return buildReportResult(REPORT_KEY, "Báo cáo doanh thu đơn hàng", headerNote, body);
    }
}
