package com.motoshop.controller.web;

import com.motoshop.dto.CartItemDto;
import com.motoshop.dto.CheckoutForm;
import com.motoshop.dto.CheckoutRequest;
import com.motoshop.dto.OrderConfirmationDto;
import com.motoshop.exception.OrderValidationException;
import com.motoshop.exception.PaymentFailedException;
import com.motoshop.pattern.structural.facade.CheckoutFacade;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;

/**
 * Controller thanh toan dat hang.
 * Tuan thu quy tac MVC: chi goi duy nhat {@link CheckoutFacade}.
 */
@Controller
@RequestMapping("/checkout")
public class CheckoutController {

    private final CheckoutFacade checkoutFacade;

    public CheckoutController(CheckoutFacade checkoutFacade) {
        this.checkoutFacade = checkoutFacade;
    }

    @GetMapping
    public String showCheckout(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        List<CartItemDto> cartItems = getCartItems(session);
        if (cartItems.isEmpty()) {
            redirectAttributes.addFlashAttribute("cartError", "Giỏ hàng trống, vui lòng chọn xe trước khi thanh toán.");
            return "redirect:/cart";
        }
        model.addAttribute("checkoutForm", new CheckoutForm());
        populateCheckoutModel(model, cartItems);
        return "web/checkout";
    }

    @PostMapping
    public String placeOrder(@Valid @ModelAttribute("checkoutForm") CheckoutForm checkoutForm,
                             BindingResult bindingResult,
                             HttpSession session,
                             Principal principal,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        List<CartItemDto> cartItems = getCartItems(session);
        if (cartItems.isEmpty()) {
            redirectAttributes.addFlashAttribute("cartError", "Giỏ hàng trống, vui lòng chọn xe trước khi thanh toán.");
            return "redirect:/cart";
        }
        if (bindingResult.hasErrors()) {
            populateCheckoutModel(model, cartItems);
            return "web/checkout";
        }

        List<CheckoutRequest.CartItemLine> lines = cartItems.stream()
                .map(i -> new CheckoutRequest.CartItemLine(i.variantId(), i.quantity()))
                .toList();

        CheckoutRequest request = new CheckoutRequest(
                principal.getName(),
                lines,
                checkoutForm.getProvince(),
                checkoutForm.getAccessoryIds(),
                checkoutForm.getInsuranceId(),
                checkoutForm.getPromotionCode(),
                checkoutForm.isPayFull(),
                null,
                checkoutForm.getPaymentMethod()
        );

        try {
            OrderConfirmationDto confirmation = checkoutFacade.placeOrder(request);
            session.removeAttribute(CartController.SESSION_CART_KEY);
            redirectAttributes.addFlashAttribute("orderSuccess",
                    "Đặt hàng thành công! Mã đơn #" + confirmation.orderId()
                            + " — Mã giao dịch: " + confirmation.transactionRef());
            return "redirect:/orders/" + confirmation.orderId();
        } catch (OrderValidationException | PaymentFailedException | IllegalStateException ex) {
            model.addAttribute("checkoutError", ex.getMessage());
            populateCheckoutModel(model, cartItems);
            return "web/checkout";
        }
    }

    private void populateCheckoutModel(Model model, List<CartItemDto> cartItems) {
        BigDecimal subtotal = cartItems.stream()
                .map(CartItemDto::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        model.addAttribute("cartItems", cartItems);
        model.addAttribute("cartSubtotal", subtotal);
        model.addAttribute("options", checkoutFacade.getCheckoutOptions());
    }

    @SuppressWarnings("unchecked")
    private List<CartItemDto> getCartItems(HttpSession session) {
        Object attr = session.getAttribute(CartController.SESSION_CART_KEY);
        if (attr instanceof List<?> list) {
            return (List<CartItemDto>) list;
        }
        return List.of();
    }
}
