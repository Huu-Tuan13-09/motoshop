package com.motoshop.controller.api;

import com.motoshop.model.enums.PaymentMethod;
import com.motoshop.pattern.structural.adapter.WebhookVerificationResult;
import com.motoshop.service.impl.PaymentWebhookService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Webhook / IPN endpoints thuc te cho VNPay, MoMo va chuyen khoan ngan hang.
 */
@RestController
@RequestMapping("/api/v1/payments")
public class PaymentWebhookApiController {

    private final PaymentWebhookService webhookService;

    public PaymentWebhookApiController(PaymentWebhookService webhookService) {
        this.webhookService = webhookService;
    }

    @GetMapping(value = "/vnpay/ipn", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> vnpayIpnGet(@RequestParam Map<String, String> queryParams,
                                              @RequestHeader Map<String, String> headers) {
        WebhookVerificationResult result = webhookService.processWebhook(
                PaymentMethod.VNPAY, queryParams, null, headers);
        return ResponseEntity.status(result.signatureValid() ? 200 : 400).body(result.ackBody());
    }

    @PostMapping(value = "/vnpay/ipn", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> vnpayIpnPost(@RequestParam Map<String, String> queryParams,
                                               @RequestBody(required = false) String rawBody,
                                               @RequestHeader Map<String, String> headers) {
        WebhookVerificationResult result = webhookService.processWebhook(
                PaymentMethod.VNPAY, queryParams, rawBody, headers);
        return ResponseEntity.status(result.signatureValid() ? 200 : 400).body(result.ackBody());
    }

    @PostMapping(value = "/momo/ipn", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> momoIpn(@RequestBody String rawBody,
                                          @RequestHeader Map<String, String> headers) {
        WebhookVerificationResult result = webhookService.processWebhook(
                PaymentMethod.MOMO, Map.of(), rawBody, headers);
        return ResponseEntity.status(result.signatureValid() ? 200 : 400).body(result.ackBody());
    }

    @PostMapping(value = "/bank-transfer/webhook", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> bankWebhook(@RequestBody String rawBody,
                                              @RequestHeader Map<String, String> headers) {
        WebhookVerificationResult result = webhookService.processWebhook(
                PaymentMethod.BANK_TRANSFER, Map.of(), rawBody, headers);
        return ResponseEntity.status(result.signatureValid() ? 200 : 400).body(result.ackBody());
    }
}
