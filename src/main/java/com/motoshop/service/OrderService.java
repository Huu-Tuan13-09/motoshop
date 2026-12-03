package com.motoshop.service;

import com.motoshop.dto.AdminOrderRowDto;
import com.motoshop.dto.OrderDetailDto;
import com.motoshop.dto.OrderSummaryDto;
import com.motoshop.model.enums.OrderStatus;
import java.util.List;

/**
 * Nghiep vu tra cuu, chuyen trang thai va huy don hang.
 */
public interface OrderService {

    List<OrderSummaryDto> getOrdersForUser(String email);

    List<AdminOrderRowDto> listOrdersForStaff(OrderStatus statusFilter);

    OrderDetailDto getOrderDetail(Long orderId, String requesterEmail, boolean isStaffOrAdmin);

    void cancelOrderByCustomer(Long orderId, String customerEmail);

    void transitionOrderStatus(Long orderId, OrderStatus targetStatus, String actorEmail);
}
