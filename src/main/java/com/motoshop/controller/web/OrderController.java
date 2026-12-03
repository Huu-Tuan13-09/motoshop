package com.motoshop.controller.web;

import com.motoshop.exception.IllegalStateTransitionException;
import com.motoshop.service.OrderService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

/**
 * Controller lich su don hang, chi tiet don va huy don cua khach hang.
 */
@Controller
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public String listMyOrders(Principal principal, Model model) {
        model.addAttribute("orders", orderService.getOrdersForUser(principal.getName()));
        return "web/orders";
    }

    @GetMapping("/{id}")
    public String orderDetail(@PathVariable Long id, Authentication authentication, Model model) {
        boolean isStaffOrAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()) || "ROLE_STAFF".equals(a.getAuthority()));
        model.addAttribute("order", orderService.getOrderDetail(id, authentication.getName(), isStaffOrAdmin));
        return "web/order-detail";
    }

    @PostMapping("/{id}/cancel")
    public String cancelOrder(@PathVariable Long id,
                              Principal principal,
                              RedirectAttributes redirectAttributes) {
        try {
            orderService.cancelOrderByCustomer(id, principal.getName());
            redirectAttributes.addFlashAttribute("orderSuccess", "Đã hủy đơn hàng #" + id + " và hoàn trả tồn kho.");
        } catch (IllegalStateTransitionException ex) {
            redirectAttributes.addFlashAttribute("orderError", ex.getMessage());
        }
        return "redirect:/orders/" + id;
    }
}
