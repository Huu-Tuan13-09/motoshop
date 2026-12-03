package com.motoshop.service.impl;

import com.motoshop.dto.OrderDetailDto;
import com.motoshop.dto.OrderSummaryDto;
import com.motoshop.exception.IllegalStateTransitionException;
import com.motoshop.exception.ResourceNotFoundException;
import com.motoshop.model.entity.Order;
import com.motoshop.model.entity.OrderItem;
import com.motoshop.model.entity.OrderStatusHistory;
import com.motoshop.model.entity.User;
import com.motoshop.model.entity.VehicleVariant;
import com.motoshop.model.enums.OrderStatus;
import com.motoshop.pattern.behavioral.state.OrderState;
import com.motoshop.pattern.behavioral.state.OrderStateFactory;
import com.motoshop.pattern.structural.proxy.CachedVehicleCatalogProxy;
import com.motoshop.repository.OrderRepository;
import com.motoshop.repository.UserRepository;
import com.motoshop.repository.VehicleVariantRepository;
import com.motoshop.service.OrderService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Cai dat nghiep vu lich su don hang va huy don theo State pattern.
 */
@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final VehicleVariantRepository variantRepository;
    private final CachedVehicleCatalogProxy catalogProxy;

    public OrderServiceImpl(OrderRepository orderRepository,
                            UserRepository userRepository,
                            VehicleVariantRepository variantRepository,
                            CachedVehicleCatalogProxy catalogProxy) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.variantRepository = variantRepository;
        this.catalogProxy = catalogProxy;
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderSummaryDto> getOrdersForUser(String email) {
        User user = userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản."));
        return orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(o -> {
                    int totalVehicles = o.getItems().stream().mapToInt(OrderItem::getQuantity).sum();
                    String firstVehicle = o.getItems().isEmpty()
                            ? "Đơn hàng"
                            : o.getItems().get(0).getVariant().getVehicle().getName();
                    return new OrderSummaryDto(
                            o.getId(),
                            o.getStatus(),
                            o.getStatus().getDisplayName(),
                            o.getTotalPrice(),
                            o.getDepositAmount(),
                            o.getPaymentMethod().getDisplayName(),
                            o.getCreatedAt(),
                            totalVehicles,
                            firstVehicle
                    );
                })
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDetailDto getOrderDetail(Long orderId, String requesterEmail, boolean isStaffOrAdmin) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng #" + orderId));
        if (!isStaffOrAdmin && !order.getUser().getEmail().equalsIgnoreCase(requesterEmail)) {
            throw new AccessDeniedException("Bạn không có quyền xem đơn hàng này.");
        }

        List<OrderDetailDto.OrderItemView> itemViews = order.getItems().stream()
                .map(item -> {
                    BigDecimal lineTotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                    return new OrderDetailDto.OrderItemView(
                            item.getVariant().getVehicle().getName(),
                            item.getVariant().getColorName(),
                            item.getVariant().getSku(),
                            item.getQuantity(),
                            item.getUnitPrice(),
                            lineTotal
                    );
                })
                .toList();

        List<OrderDetailDto.AccessoryView> accessoryViews = order.getAccessories().stream()
                .map(oa -> new OrderDetailDto.AccessoryView(oa.getAccessory().getName(), oa.getAccessory().getPrice()))
                .toList();

        List<OrderDetailDto.PaymentView> paymentViews = order.getPayments().stream()
                .map(p -> new OrderDetailDto.PaymentView(
                        p.getGateway().getDisplayName(), p.getAmount(), p.getStatus(), p.getTransactionRef()))
                .toList();

        List<OrderDetailDto.HistoryView> historyViews = order.getStatusHistories().stream()
                .map(h -> new OrderDetailDto.HistoryView(
                        h.getFromStatus() != null ? h.getFromStatus().getDisplayName() : "Khởi tạo",
                        h.getToStatus().getDisplayName(),
                        h.getChangedBy(),
                        h.getChangedAt()))
                .toList();

        return new OrderDetailDto(
                order.getId(),
                order.getStatus(),
                order.getStatus().getDisplayName(),
                order.getUser().getFullName(),
                order.getUser().getEmail(),
                order.getUser().getPhone(),
                order.getProvince(),
                order.getTotalPrice(),
                order.getDepositAmount(),
                order.getPaymentMethod().getDisplayName(),
                order.getPromotion() != null ? order.getPromotion().getCode() : null,
                order.getInsurance() != null ? order.getInsurance().getName() : null,
                order.getCreatedAt(),
                order.getStatus() == OrderStatus.PENDING,
                itemViews,
                accessoryViews,
                paymentViews,
                historyViews
        );
    }

    @Override
    @Transactional
    public void cancelOrderByCustomer(Long orderId, String customerEmail) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng #" + orderId));
        if (!order.getUser().getEmail().equalsIgnoreCase(customerEmail)) {
            throw new AccessDeniedException("Bạn không có quyền hủy đơn hàng này.");
        }
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalStateTransitionException(
                    "Khách hàng chỉ được hủy đơn khi đang ở trạng thái Chờ xác nhận.");
        }

        OrderState currentState = OrderStateFactory.fromStatus(order.getStatus());
        OrderState cancelledState = currentState.cancel();
        OrderStatus previous = order.getStatus();
        order.setStatus(cancelledState.getStatus());

        OrderStatusHistory history = new OrderStatusHistory();
        history.setOrder(order);
        history.setFromStatus(previous);
        history.setToStatus(cancelledState.getStatus());
        history.setChangedBy(customerEmail);
        history.setChangedAt(LocalDateTime.now());
        order.getStatusHistories().add(history);

        // Hoan tra ton kho
        for (OrderItem item : order.getItems()) {
            VehicleVariant variant = item.getVariant();
            variant.setStockQty(variant.getStockQty() + item.getQuantity());
            variantRepository.save(variant);
        }

        orderRepository.save(order);
        catalogProxy.evictAll();
    }
}
