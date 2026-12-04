package com.motoshop.controller.api;

import com.motoshop.dto.CartItemDto;
import com.motoshop.dto.CheckoutOptionsDto;
import com.motoshop.dto.CheckoutRequest;
import com.motoshop.dto.OrderConfirmationDto;
import com.motoshop.exception.OrderValidationException;
import com.motoshop.model.enums.PaymentMethod;
import com.motoshop.pattern.structural.facade.CheckoutFacade;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;

/**
 * RESTful API dat hang & thanh toan qua {@link CheckoutFacade} (ho tro Idempotency-Key).
 */
@RestController
@RequestMapping("/api/v1/checkout")
public class CheckoutApiController {

    private final CheckoutFacade checkoutFacade;

    public CheckoutApiController(CheckoutFacade checkoutFacade) {
        this.checkoutFacade = checkoutFacade;
    }

    @GetMapping("/options")
    public ResponseEntity<CheckoutOptionsDto> getOptions() {
        return ResponseEntity.ok(checkoutFacade.getCheckoutOptions());
    }

    @PostMapping
    public ResponseEntity<OrderConfirmationDto> placeOrder(
            @Valid @RequestBody CheckoutPayload payload,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            HttpServletRequest httpRequest,
            Principal principal) {

        HttpSession session = httpRequest.getSession(false);
        List<CheckoutRequest.CartItemLine> itemLines;
        boolean usedSessionCart = false;
        if (payload.items() != null && !payload.items().isEmpty()) {
            itemLines = payload.items();
        } else {
            List<CartItemDto> sessionItems = CartApiController.getCartItems(session);
            if (sessionItems.isEmpty()) {
                throw new OrderValidationException("Giỏ hàng đang trống, vui lòng chọn xe trước khi thanh toán.");
            }
            itemLines = sessionItems.stream()
                    .map(i -> new CheckoutRequest.CartItemLine(i.variantId(), i.quantity()))
                    .toList();
            usedSessionCart = true;
        }

        String clientIp = resolveClientIp(httpRequest);
        CheckoutRequest request = new CheckoutRequest(
                principal.getName(),
                itemLines,
                payload.province(),
                payload.accessoryIds(),
                payload.insuranceId(),
                payload.promotionCode(),
                payload.payFull(),
                payload.customDepositAmount(),
                payload.paymentMethod(),
                idempotencyKey,
                clientIp
        );

        OrderConfirmationDto confirmation = checkoutFacade.placeOrder(request);
        if (usedSessionCart && session != null) {
            session.removeAttribute(CartApiController.SESSION_CART_KEY);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(confirmation);
    }

    private String resolveClientIp(HttpServletRequest req) {
        String forwarded = req.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return req.getRemoteAddr() != null ? req.getRemoteAddr() : "127.0.0.1";
    }

    public record CheckoutPayload(
            List<CheckoutRequest.CartItemLine> items,
            @NotBlank(message = "Vui lòng chọn tỉnh/thành đăng ký") String province,
            List<Long> accessoryIds,
            Long insuranceId,
            String promotionCode,
            boolean payFull,
            BigDecimal customDepositAmount,
            @NotNull(message = "Vui lòng chọn phương thức thanh toán") PaymentMethod paymentMethod
    ) {
    }
}
