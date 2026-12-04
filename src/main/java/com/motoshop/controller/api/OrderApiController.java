package com.motoshop.controller.api;

import com.motoshop.dto.CursorPageDto;
import com.motoshop.dto.OrderDetailDto;
import com.motoshop.dto.OrderSummaryDto;
import com.motoshop.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.Map;

/**
 * RESTful API lich su va chi tiet don hang cua khach hang (Cursor Pagination + @EntityGraph).
 */
@RestController
@RequestMapping("/api/v1/orders")
public class OrderApiController {

    private final OrderService orderService;

    public OrderApiController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public ResponseEntity<CursorPageDto<OrderSummaryDto>> listMyOrders(
            Principal principal,
            @RequestParam(required = false) Long cursor,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(orderService.getOrdersForUserCursor(principal.getName(), cursor, limit));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderDetailDto> orderDetail(@PathVariable Long id,
                                                      Principal principal,
                                                      Authentication authentication) {
        boolean isStaffOrAdmin = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()) || "ROLE_STAFF".equals(a.getAuthority()));
        return ResponseEntity.ok(orderService.getOrderDetail(id, principal.getName(), isStaffOrAdmin));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<Map<String, String>> cancelOrder(@PathVariable Long id, Principal principal) {
        orderService.cancelOrderByCustomer(id, principal.getName());
        return ResponseEntity.ok(Map.of("message", "Đã hủy đơn hàng #" + id + " và hoàn trả tồn kho."));
    }
}
