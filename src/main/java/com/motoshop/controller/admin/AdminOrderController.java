package com.motoshop.controller.admin;

import com.motoshop.exception.IllegalStateTransitionException;
import com.motoshop.model.enums.OrderStatus;
import com.motoshop.service.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

/**
 * Controller xu ly don hang danh cho Staff va Admin (ap dung State + Observer + Bridge).
 */
@Controller
@RequestMapping("/admin/orders")
public class AdminOrderController {

    private final OrderService orderService;

    public AdminOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public String listOrders(@RequestParam(required = false) OrderStatus status, Model model) {
        model.addAttribute("orders", orderService.listOrdersForStaff(status));
        model.addAttribute("selectedStatus", status);
        model.addAttribute("statuses", OrderStatus.values());
        return "admin/orders";
    }

    @PostMapping("/{id}/confirm")
    public String confirm(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
        return transition(id, OrderStatus.CONFIRMED, principal, redirectAttributes);
    }

    @PostMapping("/{id}/deposit")
    public String deposit(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
        return transition(id, OrderStatus.DEPOSITED, principal, redirectAttributes);
    }

    @PostMapping("/{id}/ready")
    public String markReady(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
        return transition(id, OrderStatus.READY, principal, redirectAttributes);
    }

    @PostMapping("/{id}/deliver")
    public String deliver(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
        return transition(id, OrderStatus.DELIVERED, principal, redirectAttributes);
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
        return transition(id, OrderStatus.CANCELLED, principal, redirectAttributes);
    }

    private String transition(Long id, OrderStatus targetStatus, Principal principal, RedirectAttributes redirectAttributes) {
        try {
            orderService.transitionOrderStatus(id, targetStatus, principal.getName());
            redirectAttributes.addFlashAttribute("successMessage",
                    "Đã chuyển đơn hàng #" + id + " sang trạng thái " + targetStatus.getDisplayName() + ".");
        } catch (IllegalStateTransitionException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/orders";
    }
}
