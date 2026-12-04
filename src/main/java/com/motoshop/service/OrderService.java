package com.motoshop.service;

import com.motoshop.dto.AdminOrderRowDto;
import com.motoshop.dto.CursorPageDto;
import com.motoshop.dto.OrderDetailDto;
import com.motoshop.dto.OrderSummaryDto;
import com.motoshop.model.enums.OrderStatus;
import java.util.List;

/**
 * Nghiep vu tra cuu, chuyen trang thai va huy don hang (ho tro Cursor Pagination).
 */
public interface OrderService {

    List<OrderSummaryDto> getOrdersForUser(String email);

    CursorPageDto<OrderSummaryDto> getOrdersForUserCursor(String email, Long cursor, int limit);

    List<AdminOrderRowDto> listOrdersForStaff(OrderStatus statusFilter);

    CursorPageDto<AdminOrderRowDto> listOrdersForStaffCursor(OrderStatus statusFilter, Long cursor, int limit);

    OrderDetailDto getOrderDetail(Long orderId, String requesterEmail, boolean isStaffOrAdmin);

    void cancelOrderByCustomer(Long orderId, String customerEmail);

    void transitionOrderStatus(Long orderId, OrderStatus targetStatus, String actorEmail);
}
