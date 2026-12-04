package com.motoshop.controller.api;

import com.motoshop.dto.CartItemDto;
import com.motoshop.service.CartService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

/**
 * RESTful API gio hang su dung Spring Session (Redis o prod / JDBC o dev).
 */
@RestController
@RequestMapping("/api/v1/cart")
public class CartApiController {

    public static final String SESSION_CART_KEY = "cartItems";

    private final CartService cartService;

    public CartApiController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public ResponseEntity<CartResponse> viewCart(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        List<CartItemDto> current = getCartItems(session);
        List<CartItemDto> refreshed = cartService.refreshCart(current);
        if (session != null && !refreshed.equals(current)) {
            session.setAttribute(SESSION_CART_KEY, refreshed);
        }
        return ResponseEntity.ok(toResponse(refreshed));
    }

    @PostMapping("/items")
    public ResponseEntity<CartResponse> addItem(@Valid @RequestBody AddCartItemRequest body,
                                                HttpServletRequest request) {
        HttpSession session = request.getSession(true);
        List<CartItemDto> updated = cartService.addItem(getCartItems(session), body.variantId(), body.quantity());
        session.setAttribute(SESSION_CART_KEY, updated);
        return ResponseEntity.ok(toResponse(updated));
    }

    @PutMapping("/items/{variantId}")
    public ResponseEntity<CartResponse> updateItem(@PathVariable Long variantId,
                                                   @Valid @RequestBody UpdateCartItemRequest body,
                                                   HttpServletRequest request) {
        HttpSession session = request.getSession(true);
        List<CartItemDto> updated = cartService.updateQuantity(getCartItems(session), variantId, body.quantity());
        session.setAttribute(SESSION_CART_KEY, updated);
        return ResponseEntity.ok(toResponse(updated));
    }

    @DeleteMapping("/items/{variantId}")
    public ResponseEntity<CartResponse> removeItem(@PathVariable Long variantId, HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        List<CartItemDto> updated = cartService.removeItem(getCartItems(session), variantId);
        if (session != null) {
            session.setAttribute(SESSION_CART_KEY, updated);
        }
        return ResponseEntity.ok(toResponse(updated));
    }

    @DeleteMapping
    public ResponseEntity<CartResponse> clearCart(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.removeAttribute(SESSION_CART_KEY);
        }
        return ResponseEntity.ok(new CartResponse(List.of(), BigDecimal.ZERO));
    }

    private CartResponse toResponse(List<CartItemDto> items) {
        return new CartResponse(items, cartService.calculateSubtotal(items));
    }

    @SuppressWarnings("unchecked")
    public static List<CartItemDto> getCartItems(HttpSession session) {
        if (session == null) {
            return List.of();
        }
        Object attr = session.getAttribute(SESSION_CART_KEY);
        if (attr instanceof List<?> list) {
            return (List<CartItemDto>) list;
        }
        return List.of();
    }

    public record AddCartItemRequest(
            @NotNull(message = "Thiếu mã phiên bản xe") Long variantId,
            @Min(value = 1, message = "Số lượng phải >= 1") int quantity
    ) {
    }

    public record UpdateCartItemRequest(
            @Min(value = 0, message = "Số lượng không hợp lệ") int quantity
    ) {
    }

    public record CartResponse(List<CartItemDto> items, BigDecimal subtotal) {
    }
}
