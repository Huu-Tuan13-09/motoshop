package com.motoshop.service.impl;

import com.motoshop.dto.CartItemDto;
import com.motoshop.exception.OrderValidationException;
import com.motoshop.exception.ResourceNotFoundException;
import com.motoshop.model.entity.Vehicle;
import com.motoshop.model.entity.VehicleVariant;
import com.motoshop.model.enums.VehicleStatus;
import com.motoshop.repository.VehicleVariantRepository;
import com.motoshop.service.CartService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Cai dat nghiep vu gio hang luu session.
 */
@Service
@Transactional(readOnly = true)
public class CartServiceImpl implements CartService {

    private final VehicleVariantRepository variantRepository;

    public CartServiceImpl(VehicleVariantRepository variantRepository) {
        this.variantRepository = variantRepository;
    }

    @Override
    public List<CartItemDto> addItem(List<CartItemDto> currentCart, Long variantId, int quantity) {
        if (quantity <= 0) {
            throw new OrderValidationException("Số lượng thêm vào giỏ phải lớn hơn 0.");
        }
        VehicleVariant variant = variantRepository.findById(variantId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiên bản xe #" + variantId));
        Vehicle vehicle = variant.getVehicle();
        if (vehicle.getStatus() != VehicleStatus.ACTIVE) {
            throw new OrderValidationException("Mẫu xe này hiện không còn mở bán.");
        }

        int stock = variant.getStockQty() != null ? variant.getStockQty() : 0;
        List<CartItemDto> updated = currentCart == null ? new ArrayList<>() : new ArrayList<>(currentCart);

        for (int i = 0; i < updated.size(); i++) {
            CartItemDto existing = updated.get(i);
            if (existing.variantId().equals(variantId)) {
                int newQty = existing.quantity() + quantity;
                if (newQty > stock) {
                    throw new OrderValidationException("Tồn kho chỉ còn " + stock + " xe.");
                }
                updated.set(i, toCartItemDto(variant, newQty));
                return new ArrayList<>(updated);
            }
        }

        if (quantity > stock) {
            throw new OrderValidationException("Tồn kho chỉ còn " + stock + " xe.");
        }
        updated.add(toCartItemDto(variant, quantity));
        return new ArrayList<>(updated);
    }

    @Override
    public List<CartItemDto> updateQuantity(List<CartItemDto> currentCart, Long variantId, int quantity) {
        if (currentCart == null || currentCart.isEmpty()) {
            return new ArrayList<>();
        }
        if (quantity <= 0) {
            return removeItem(currentCart, variantId);
        }
        VehicleVariant variant = variantRepository.findById(variantId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiên bản xe #" + variantId));
        int stock = variant.getStockQty() != null ? variant.getStockQty() : 0;
        if (quantity > stock) {
            throw new OrderValidationException("Số lượng vượt quá tồn kho (" + stock + " xe).");
        }

        List<CartItemDto> updated = new ArrayList<>();
        for (CartItemDto item : currentCart) {
            if (item.variantId().equals(variantId)) {
                updated.add(toCartItemDto(variant, quantity));
            } else {
                updated.add(item);
            }
        }
        return new ArrayList<>(updated);
    }

    @Override
    public List<CartItemDto> removeItem(List<CartItemDto> currentCart, Long variantId) {
        if (currentCart == null) {
            return new ArrayList<>();
        }
        return currentCart.stream()
                .filter(item -> !item.variantId().equals(variantId))
                .collect(java.util.stream.Collectors.toCollection(ArrayList::new));
    }

    @Override
    public List<CartItemDto> refreshCart(List<CartItemDto> currentCart) {
        if (currentCart == null || currentCart.isEmpty()) {
            return new ArrayList<>();
        }
        List<CartItemDto> refreshed = new ArrayList<>();
        for (CartItemDto item : currentCart) {
            variantRepository.findById(item.variantId())
                    .filter(v -> v.getVehicle() != null && v.getVehicle().getStatus() == VehicleStatus.ACTIVE)
                    .ifPresent(variant -> {
                        int stock = variant.getStockQty() != null ? variant.getStockQty() : 0;
                        if (stock > 0) {
                            refreshed.add(toCartItemDto(variant, Math.min(item.quantity(), stock)));
                        }
                    });
        }
        return new ArrayList<>(refreshed);
    }

    @Override
    public BigDecimal calculateSubtotal(List<CartItemDto> cart) {
        if (cart == null || cart.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return cart.stream()
                .map(CartItemDto::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private CartItemDto toCartItemDto(VehicleVariant variant, int quantity) {
        Vehicle vehicle = variant.getVehicle();
        BigDecimal adj = variant.getPriceAdjustment() != null ? variant.getPriceAdjustment() : BigDecimal.ZERO;
        BigDecimal unitPrice = vehicle.getBasePrice().add(adj);
        return new CartItemDto(
                variant.getId(),
                vehicle.getId(),
                vehicle.getName(),
                variant.getColorName(),
                variant.getColorHex(),
                variant.getSku(),
                unitPrice,
                quantity,
                variant.getStockQty() != null ? variant.getStockQty() : 0,
                vehicle.getImageUrl()
        );
    }
}
