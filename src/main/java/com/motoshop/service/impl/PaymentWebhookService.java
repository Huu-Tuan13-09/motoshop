package com.motoshop.service.impl;

import com.motoshop.model.entity.Order;
import com.motoshop.model.entity.Payment;
import com.motoshop.model.entity.PaymentWebhookEvent;
import com.motoshop.model.enums.OrderStatus;
import com.motoshop.model.enums.PaymentMethod;
import com.motoshop.model.enums.PaymentStatus;
import com.motoshop.pattern.behavioral.observer.OrderStatusChangedEvent;
import com.motoshop.pattern.behavioral.state.OrderState;
import com.motoshop.pattern.behavioral.state.OrderStateFactory;
import com.motoshop.pattern.structural.adapter.PaymentGateway;
import com.motoshop.pattern.structural.adapter.PaymentGatewayRegistry;
import com.motoshop.pattern.structural.adapter.WebhookVerificationResult;
import com.motoshop.repository.OrderRepository;
import com.motoshop.repository.PaymentRepository;
import com.motoshop.repository.PaymentWebhookEventRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Xu ly Webhook/IPN tu cac cong thanh toan thuc te (VNPay, MoMo, Ngan hang)
 * kem xac thuc chu ky HMAC va chong trung lap (idempotent webhook).
 */
@Service
public class PaymentWebhookService {

    private final PaymentGatewayRegistry gatewayRegistry;
    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final PaymentWebhookEventRepository webhookEventRepository;
    private final ApplicationEventPublisher eventPublisher;

    public PaymentWebhookService(PaymentGatewayRegistry gatewayRegistry,
                                 PaymentRepository paymentRepository,
                                 OrderRepository orderRepository,
                                 PaymentWebhookEventRepository webhookEventRepository,
                                 ApplicationEventPublisher eventPublisher) {
        this.gatewayRegistry = gatewayRegistry;
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.webhookEventRepository = webhookEventRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public WebhookVerificationResult processWebhook(PaymentMethod method,
                                                    Map<String, String> queryParams,
                                                    String rawBody,
                                                    Map<String, String> headers) {
        PaymentGateway gateway = gatewayRegistry.getGateway(method);
        WebhookVerificationResult verification = gateway.verifyWebhook(queryParams, rawBody, headers);

        if (!verification.signatureValid()) {
            recordWebhookEvent(method, verification.eventKey(), verification.transactionRef(), false, "INVALID_SIGNATURE", rawBody);
            return verification;
        }

        if (verification.eventKey() != null && webhookEventRepository.findByEventKey(verification.eventKey()).isPresent()) {
            return verification;
        }

        Payment payment = findPayment(verification);
        if (payment == null) {
            recordWebhookEvent(method, verification.eventKey(), verification.transactionRef(), true, "PAYMENT_NOT_FOUND", rawBody);
            return verification;
        }

        if (payment.getStatus() == PaymentStatus.SUCCESS) {
            recordWebhookEvent(method, verification.eventKey(), verification.transactionRef(), true, "ALREADY_PAID", rawBody);
            return verification;
        }

        if (verification.paymentSucceeded()) {
            payment.setStatus(PaymentStatus.SUCCESS);
            payment.setPaidAt(LocalDateTime.now());
            payment.setUpdatedAt(LocalDateTime.now());
            payment.setWebhookPayload(rawBody != null && !rawBody.isBlank() ? rawBody : String.valueOf(queryParams));
            paymentRepository.save(payment);

            Order order = payment.getOrder();
            transitionOrderToDeposited(order, method.name() + "_WEBHOOK");
            recordWebhookEvent(method, verification.eventKey(), verification.transactionRef(), true, "PROCESSED", rawBody);
        } else {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setUpdatedAt(LocalDateTime.now());
            payment.setWebhookPayload(rawBody != null && !rawBody.isBlank() ? rawBody : String.valueOf(queryParams));
            paymentRepository.save(payment);
            recordWebhookEvent(method, verification.eventKey(), verification.transactionRef(), true, "PAYMENT_FAILED", rawBody);
        }

        return verification;
    }

    private Payment findPayment(WebhookVerificationResult verification) {
        if (verification.transactionRef() != null && !verification.transactionRef().isBlank()) {
            var byTx = paymentRepository.findByTransactionRef(verification.transactionRef());
            if (byTx.isPresent()) {
                return byTx.get();
            }
        }
        if (verification.providerOrderId() != null && !verification.providerOrderId().isBlank()) {
            return paymentRepository.findByProviderOrderId(verification.providerOrderId()).orElse(null);
        }
        return null;
    }

    private void transitionOrderToDeposited(Order order, String actor) {
        OrderStatus previous = order.getStatus();
        if (previous == OrderStatus.PENDING) {
            OrderState confirmed = OrderStateFactory.fromStatus(OrderStatus.PENDING).confirm();
            order.setStatus(confirmed.getStatus());
            orderRepository.save(order);
            eventPublisher.publishEvent(new OrderStatusChangedEvent(order.getId(), OrderStatus.PENDING, confirmed.getStatus(), actor));

            OrderState deposited = confirmed.deposit();
            order.setStatus(deposited.getStatus());
            orderRepository.save(order);
            eventPublisher.publishEvent(new OrderStatusChangedEvent(order.getId(), confirmed.getStatus(), deposited.getStatus(), actor));
        } else if (previous == OrderStatus.CONFIRMED) {
            OrderState deposited = OrderStateFactory.fromStatus(OrderStatus.CONFIRMED).deposit();
            order.setStatus(deposited.getStatus());
            orderRepository.save(order);
            eventPublisher.publishEvent(new OrderStatusChangedEvent(order.getId(), previous, deposited.getStatus(), actor));
        }
    }

    private void recordWebhookEvent(PaymentMethod method,
                                    String eventKey,
                                    String txRef,
                                    boolean verified,
                                    String status,
                                    String rawBody) {
        String resolvedKey = (eventKey != null && !eventKey.isBlank())
                ? eventKey
                : method.name() + ":" + System.nanoTime();
        if (webhookEventRepository.findByEventKey(resolvedKey).isPresent()) {
            return;
        }
        PaymentWebhookEvent event = new PaymentWebhookEvent();
        event.setGateway(method);
        event.setEventKey(resolvedKey);
        event.setTransactionRef(txRef);
        event.setVerified(verified);
        event.setStatus(status);
        event.setRawPayload(rawBody);
        webhookEventRepository.save(event);
    }
}
