package com.motoshop.service.impl;

import com.motoshop.dto.AdminOrderRowDto;
import com.motoshop.dto.CursorPageDto;
import com.motoshop.dto.OrderDetailDto;
import com.motoshop.dto.OrderSummaryDto;
import com.motoshop.exception.IllegalStateTransitionException;
import com.motoshop.exception.ResourceNotFoundException;
import com.motoshop.model.entity.Order;
import com.motoshop.model.entity.OrderItem;
import com.motoshop.model.entity.User;
import com.motoshop.model.enums.OrderStatus;
import com.motoshop.pattern.behavioral.observer.OrderStatusChangedEvent;
import com.motoshop.pattern.behavioral.state.OrderState;
import com.motoshop.pattern.behavioral.state.OrderStateFactory;
import com.motoshop.repository.OrderRepository;
import com.motoshop.repository.UserRepository;
import com.motoshop.service.OrderService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.Supplier;

/**
 * Cai dat nghiep vu lich su don hang, Cursor Pagination + @EntityGraph va State + Observer.
 */
@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher eventPublisher;

    public OrderServiceImpl(OrderRepository orderRepository,
                            UserRepository userRepository,
                            ApplicationEventPublisher eventPublisher) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderSummaryDto> getOrdersForUser(String email) {
        User user = userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản."));
        return orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::toSummaryDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CursorPageDto<OrderSummaryDto> getOrdersForUserCursor(String email, Long cursor, int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 50));
        User user = userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản."));
        List<Long> idsPlusOne = orderRepository.findUserCursorIds(user.getId(), cursor, PageRequest.of(0, safeLimit + 1));
        if (idsPlusOne.isEmpty()) {
            return new CursorPageDto<>(List.of(), null, false, safeLimit);
        }
        boolean hasNext = idsPlusOne.size() > safeLimit;
        List<Long> pageIds = hasNext ? idsPlusOne.subList(0, safeLimit) : idsPlusOne;
        List<OrderSummaryDto> items = orderRepository.findAllByIdInOrderByIdDesc(pageIds)
                .stream()
                .map(this::toSummaryDto)
                .toList();
        Long nextCursor = (hasNext && !items.isEmpty()) ? items.get(items.size() - 1).id() : null;
        return new CursorPageDto<>(items, nextCursor, hasNext, safeLimit);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminOrderRowDto> listOrdersForStaff(OrderStatus statusFilter) {
        List<Order> orders = statusFilter != null
                ? orderRepository.findByStatusOrderByCreatedAtDesc(statusFilter)
                : orderRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));

        return orders.stream()
                .map(this::toAdminRowDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CursorPageDto<AdminOrderRowDto> listOrdersForStaffCursor(OrderStatus statusFilter, Long cursor, int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 50));
        List<Long> idsPlusOne = orderRepository.findAdminCursorIds(statusFilter, cursor, PageRequest.of(0, safeLimit + 1));
        if (idsPlusOne.isEmpty()) {
            return new CursorPageDto<>(List.of(), null, false, safeLimit);
        }
        boolean hasNext = idsPlusOne.size() > safeLimit;
        List<Long> pageIds = hasNext ? idsPlusOne.subList(0, safeLimit) : idsPlusOne;
        List<AdminOrderRowDto> items = orderRepository.findAllByIdInOrderByIdDesc(pageIds)
                .stream()
                .map(this::toAdminRowDto)
                .toList();
        Long nextCursor = (hasNext && !items.isEmpty()) ? items.get(items.size() - 1).id() : null;
        return new CursorPageDto<>(items, nextCursor, hasNext, safeLimit);
    }

    private OrderSummaryDto toSummaryDto(Order o) {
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
    }

    private AdminOrderRowDto toAdminRowDto(Order o) {
        int totalVehicles = o.getItems().stream().mapToInt(OrderItem::getQuantity).sum();
        String firstVehicle = o.getItems().isEmpty()
                ? "Đơn hàng"
                : o.getItems().get(0).getVariant().getVehicle().getName();
        OrderState state = OrderStateFactory.fromStatus(o.getStatus());
        return new AdminOrderRowDto(
                o.getId(),
                o.getUser().getFullName(),
                o.getUser().getEmail(),
                o.getStatus(),
                o.getStatus().getDisplayName(),
                o.getTotalPrice(),
                o.getDepositAmount(),
                o.getPaymentMethod().getDisplayName(),
                o.getCreatedAt(),
                totalVehicles,
                firstVehicle,
                canPerform(state::confirm),
                canPerform(state::deposit),
                canPerform(state::markReady),
                canPerform(state::deliver),
                canPerform(state::cancel)
        );
    }

    private boolean canPerform(Supplier<OrderState> transition) {
        try {
            transition.get();
            return true;
        } catch (IllegalStateTransitionException ex) {
            return false;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDetailDto getOrderDetail(Long orderId, String requesterEmail, boolean isStaffOrAdmin) {
        Order order = orderRepository.findWithDetailsById(orderId)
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
        Order order = orderRepository.findWithDetailsById(orderId)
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
        orderRepository.save(order);

        eventPublisher.publishEvent(new OrderStatusChangedEvent(
                order.getId(), previous, cancelledState.getStatus(), customerEmail));
    }

    @Override
    @Transactional
    public void transitionOrderStatus(Long orderId, OrderStatus targetStatus, String actorEmail) {
        Order order = orderRepository.findWithDetailsById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng #" + orderId));
        OrderState currentState = OrderStateFactory.fromStatus(order.getStatus());
        OrderState nextState = switch (targetStatus) {
            case CONFIRMED -> currentState.confirm();
            case DEPOSITED -> currentState.deposit();
            case READY -> currentState.markReady();
            case DELIVERED -> currentState.deliver();
            case CANCELLED -> currentState.cancel();
            case PENDING -> throw new IllegalStateTransitionException("Không thể chuyển ngược về trạng thái Chờ xác nhận.");
        };

        OrderStatus previous = order.getStatus();
        order.setStatus(nextState.getStatus());
        orderRepository.save(order);

        eventPublisher.publishEvent(new OrderStatusChangedEvent(
                order.getId(), previous, nextState.getStatus(), actorEmail));
    }
}
