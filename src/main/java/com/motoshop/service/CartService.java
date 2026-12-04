package com.motoshop.service;

import com.motoshop.dto.CartItemDto;
import java.math.BigDecimal;
import java.util.List;

/**
 * Nghiep vu quan ly gio hang trong session.
 */
public interface CartService {

    List<CartItemDto> addItem(List<CartItemDto> currentCart, Long variantId, int quantity);

    List<CartItemDto> updateQuantity(List<CartItemDto> currentCart, Long variantId, int quantity);

    List<CartItemDto> removeItem(List<CartItemDto> currentCart, Long variantId);

    List<CartItemDto> refreshCart(List<CartItemDto> currentCart);

    BigDecimal calculateSubtotal(List<CartItemDto> cart);
}
