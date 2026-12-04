package com.motoshop.pattern.behavioral.template;

import com.motoshop.model.entity.Brand;
import com.motoshop.model.entity.Motorbike;
import com.motoshop.model.entity.Order;
import com.motoshop.model.entity.OrderItem;
import com.motoshop.model.entity.User;
import com.motoshop.model.entity.VehicleVariant;
import com.motoshop.model.enums.OrderStatus;
import com.motoshop.model.enums.PaymentMethod;
import com.motoshop.repository.OrderItemRepository;
import com.motoshop.repository.OrderRepository;
import com.motoshop.repository.VehicleVariantRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Unit test cho pattern Template Method (6.16):
 * kiem tra thu tu goi cac buoc trong generate() va noi dung 3 lop bao cao.
 */
@ExtendWith(MockitoExtension.class)
class ReportTemplateMethodTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private VehicleVariantRepository variantRepository;
    @Mock
    private OrderItemRepository orderItemRepository;

    @Test
    void generateExecutesTemplateStepsInExactOrder() {
        List<String> stepOrder = new ArrayList<>();

        AbstractReportGenerator<String> spyGenerator = new AbstractReportGenerator<>() {
            @Override
            protected List<String> fetchData() {
                stepOrder.add("fetchData");
                return List.of("A,B");
            }

            @Override
            protected ReportBody aggregate(List<String> rawData) {
                stepOrder.add("aggregate");
                return new ReportBody(
                        List.of("Cột"),
                        rawData.stream().map(List::of).toList(),
                        List.of(new ReportResult.SummaryMetric("Số dòng", "1"))
                );
            }

            @Override
            protected String addHeader() {
                stepOrder.add("addHeader");
                return "Header tùy chỉnh";
            }

            @Override
            protected ReportResult format(String headerNote, ReportBody body) {
                stepOrder.add("format");
                return buildReportResult("test", "Báo cáo mẫu", headerNote, body);
            }
        };

        ReportResult result = spyGenerator.generate();

        assertEquals(List.of("fetchData", "aggregate", "addHeader", "format"), stepOrder);
        assertEquals("Header tùy chỉnh", result.headerNote());
        assertTrue(result.csvContent().contains("\"A,B\""));
    }

    @Test
    void revenueReportExcludesCancelledOrdersFromTotals() {
        User customer = new User();
        customer.setFullName("Nguyễn Văn An");

        Order confirmed = new Order();
        confirmed.setId(1L);
        confirmed.setUser(customer);
        confirmed.setStatus(OrderStatus.CONFIRMED);
        confirmed.setPaymentMethod(PaymentMethod.VNPAY);
        confirmed.setDepositAmount(new BigDecimal("5000000"));
        confirmed.setTotalPrice(new BigDecimal("50000000"));
        confirmed.setCreatedAt(LocalDateTime.of(2026, 12, 1, 10, 0));

        Order cancelled = new Order();
        cancelled.setId(2L);
        cancelled.setUser(customer);
        cancelled.setStatus(OrderStatus.CANCELLED);
        cancelled.setPaymentMethod(PaymentMethod.MOMO);
        cancelled.setDepositAmount(new BigDecimal("2000000"));
        cancelled.setTotalPrice(new BigDecimal("20000000"));
        cancelled.setCreatedAt(LocalDateTime.of(2026, 12, 2, 11, 0));

        when(orderRepository.findAllWithUserForReport()).thenReturn(List.of(confirmed, cancelled));

        RevenueReportGenerator generator = new RevenueReportGenerator(orderRepository);
        ReportResult result = generator.generate();

        assertEquals("revenue", result.reportKey());
        assertEquals(2, result.rows().size());
        assertEquals("1", result.summaryMetrics().get(0).value());
        assertEquals("1", result.summaryMetrics().get(1).value());
        assertTrue(result.summaryMetrics().get(3).value().contains("50.000.000"));
        assertTrue(result.csvContent().contains("Báo cáo doanh thu đơn hàng"));
    }

    @Test
    void inventoryReportFlagsLowStockAndCalculatesTotalValue() {
        Motorbike wave = new Motorbike();
        wave.setName("Wave Alpha");
        wave.setBasePrice(new BigDecimal("18000000"));

        VehicleVariant v1 = new VehicleVariant();
        v1.setSku("WAV-RED");
        v1.setColorName("Đỏ");
        v1.setVehicle(wave);
        v1.setPriceAdjustment(BigDecimal.ZERO);
        v1.setStockQty(2);

        VehicleVariant v2 = new VehicleVariant();
        v2.setSku("WAV-BLK");
        v2.setColorName("Đen");
        v2.setVehicle(wave);
        v2.setPriceAdjustment(new BigDecimal("500000"));
        v2.setStockQty(4);

        when(variantRepository.findAllWithVehicleForReport()).thenReturn(List.of(v1, v2));

        InventoryReportGenerator generator = new InventoryReportGenerator(variantRepository);
        ReportResult result = generator.generate();

        assertEquals("inventory", result.reportKey());
        assertEquals(2, result.rows().size());
        assertEquals("Cần nhập thêm", result.rows().get(0).get(6));
        assertEquals("Ổn định", result.rows().get(1).get(6));
        // Total units = 2 + 4 = 6; Value = 2*18M + 4*18.5M = 36M + 74M = 110.000.000
        assertEquals("6", result.summaryMetrics().get(1).value());
        assertEquals("1", result.summaryMetrics().get(2).value());
        assertTrue(result.summaryMetrics().get(3).value().contains("110.000.000"));
    }

    @Test
    void topSellingReportRanksVehiclesBySoldQuantityExcludingCancelled() {
        Brand honda = new Brand();
        honda.setName("Honda");

        Motorbike sh = new Motorbike();
        sh.setId(1L);
        sh.setName("Honda SH 160i");
        sh.setBrand(honda);

        Motorbike vision = new Motorbike();
        vision.setId(2L);
        vision.setName("Honda Vision");
        vision.setBrand(honda);

        VehicleVariant shVar = new VehicleVariant();
        shVar.setVehicle(sh);
        VehicleVariant visionVar = new VehicleVariant();
        visionVar.setVehicle(vision);

        Order activeOrder = new Order();
        activeOrder.setStatus(OrderStatus.DELIVERED);
        Order cancelledOrder = new Order();
        cancelledOrder.setStatus(OrderStatus.CANCELLED);

        OrderItem item1 = new OrderItem();
        item1.setOrder(activeOrder);
        item1.setVariant(shVar);
        item1.setQuantity(3);
        item1.setUnitPrice(new BigDecimal("100000000"));

        OrderItem item2 = new OrderItem();
        item2.setOrder(activeOrder);
        item2.setVariant(visionVar);
        item2.setQuantity(5);
        item2.setUnitPrice(new BigDecimal("32000000"));

        OrderItem item3 = new OrderItem();
        item3.setOrder(cancelledOrder);
        item3.setVariant(shVar);
        item3.setQuantity(10);
        item3.setUnitPrice(new BigDecimal("100000000"));

        when(orderItemRepository.findAllWithDetailsForReport()).thenReturn(List.of(item1, item2, item3));

        TopSellingReportGenerator generator = new TopSellingReportGenerator(orderItemRepository);
        ReportResult result = generator.generate();

        assertEquals("top-selling", result.reportKey());
        assertEquals(2, result.rows().size());
        assertEquals("Honda Vision", result.rows().get(0).get(1));
        assertEquals("5", result.rows().get(0).get(3));
        assertEquals("Honda SH 160i", result.rows().get(1).get(1));
        assertEquals("3", result.rows().get(1).get(3));
        assertEquals("8", result.summaryMetrics().get(1).value());
    }
}
