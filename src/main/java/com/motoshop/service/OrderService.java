package com.motoshop.service;

import com.motoshop.dto.OrderDetailDto;
import com.motoshop.dto.OrderSummaryDto;
import java.util.List;

/**
 * Nghiep vu tra cuu va huy don hang cho khach hang.
 */
public interface OrderService {

    List<OrderSummaryDto> getOrdersForUser(String email);

    OrderDetailDto getOrderDetail(Long orderId, String requesterEmail, boolean isStaffOrAdmin);

    void cancelOrderByCustomer(Long orderId, String customerEmail);
}
