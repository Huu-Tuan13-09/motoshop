package com.motoshop.controller.api.admin;

import com.motoshop.dto.AdminOrderRowDto;
import com.motoshop.dto.CursorPageDto;
import com.motoshop.dto.OrderDetailDto;
import com.motoshop.model.enums.OrderStatus;
import com.motoshop.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.Map;

/**
 * RESTful API xu ly don hang danh cho Staff va Admin (State + Observer + Bridge + Cursor Pagination).
 */
@RestController
@RequestMapping("/api/v1/admin/orders")
public class AdminOrderApiController {

    private final OrderService orderService;

    public AdminOrderApiController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public ResponseEntity<CursorPageDto<AdminOrderRowDto>> listOrders(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) Long cursor,
            @RequestParam(defaultValue = "15") int limit) {
        return ResponseEntity.ok(orderService.listOrdersForStaffCursor(status, cursor, limit));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderDetailDto> detail(@PathVariable Long id, Principal principal) {
        return ResponseEntity.ok(orderService.getOrderDetail(id, principal.getName(), true));
    }

    @PostMapping("/{id}/confirm")
    public ResponseEntity<Map<String, String>> confirm(@PathVariable Long id, Principal principal) {
        return transition(id, OrderStatus.CONFIRMED, principal);
    }

    @PostMapping("/{id}/deposit")
    public ResponseEntity<Map<String, String>> deposit(@PathVariable Long id, Principal principal) {
        return transition(id, OrderStatus.DEPOSITED, principal);
    }

    @PostMapping("/{id}/ready")
    public ResponseEntity<Map<String, String>> markReady(@PathVariable Long id, Principal principal) {
        return transition(id, OrderStatus.READY, principal);
    }

    @PostMapping("/{id}/deliver")
    public ResponseEntity<Map<String, String>> deliver(@PathVariable Long id, Principal principal) {
        return transition(id, OrderStatus.DELIVERED, principal);
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<Map<String, String>> cancel(@PathVariable Long id, Principal principal) {
        return transition(id, OrderStatus.CANCELLED, principal);
    }

    private ResponseEntity<Map<String, String>> transition(Long id, OrderStatus targetStatus, Principal principal) {
        orderService.transitionOrderStatus(id, targetStatus, principal.getName());
        return ResponseEntity.ok(Map.of(
                "message", "Đã chuyển đơn hàng #" + id + " sang trạng thái " + targetStatus.getDisplayName() + ".",
                "status", targetStatus.name()
        ));
    }
}
