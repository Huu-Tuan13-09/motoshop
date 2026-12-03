package com.motoshop.controller.web;

import com.motoshop.dto.CartItemDto;
import com.motoshop.exception.OrderValidationException;
import com.motoshop.service.CartService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Controller gio hang luu trong session.
 */
@Controller
@RequestMapping("/cart")
public class CartController {

    public static final String SESSION_CART_KEY = "cartItems";

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public String viewCart(HttpSession session, Model model) {
        List<CartItemDto> items = getCartItems(session);
        model.addAttribute("items", items);
        model.addAttribute("subtotal", cartService.calculateSubtotal(items));
        return "web/cart";
    }

    @PostMapping("/add")
    public String addToCart(@RequestParam Long variantId,
                            @RequestParam(defaultValue = "1") int quantity,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        try {
            List<CartItemDto> updated = cartService.addItem(getCartItems(session), variantId, quantity);
            session.setAttribute(SESSION_CART_KEY, updated);
            redirectAttributes.addFlashAttribute("cartMessage", "Đã thêm xe vào giỏ hàng.");
        } catch (OrderValidationException ex) {
            redirectAttributes.addFlashAttribute("cartError", ex.getMessage());
        }
        return "redirect:/cart";
    }

    @PostMapping("/update")
    public String updateQuantity(@RequestParam Long variantId,
                                 @RequestParam int quantity,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        try {
            List<CartItemDto> updated = cartService.updateQuantity(getCartItems(session), variantId, quantity);
            session.setAttribute(SESSION_CART_KEY, updated);
            redirectAttributes.addFlashAttribute("cartMessage", "Đã cập nhật số lượng.");
        } catch (OrderValidationException ex) {
            redirectAttributes.addFlashAttribute("cartError", ex.getMessage());
        }
        return "redirect:/cart";
    }

    @PostMapping("/remove/{variantId}")
    public String removeItem(@PathVariable Long variantId, HttpSession session) {
        List<CartItemDto> updated = cartService.removeItem(getCartItems(session), variantId);
        session.setAttribute(SESSION_CART_KEY, updated);
        return "redirect:/cart";
    }

    @PostMapping("/clear")
    public String clearCart(HttpSession session) {
        session.removeAttribute(SESSION_CART_KEY);
        return "redirect:/cart";
    }

    @SuppressWarnings("unchecked")
    private List<CartItemDto> getCartItems(HttpSession session) {
        Object attr = session.getAttribute(SESSION_CART_KEY);
        if (attr instanceof List<?> list) {
            return (List<CartItemDto>) list;
        }
        return List.of();
    }
}
