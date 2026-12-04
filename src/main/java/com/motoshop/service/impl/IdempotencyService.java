package com.motoshop.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.motoshop.dto.CheckoutRequest;
import com.motoshop.dto.OrderConfirmationDto;
import com.motoshop.exception.IdempotencyConflictException;
import com.motoshop.model.entity.IdempotencyRecord;
import com.motoshop.repository.IdempotencyRecordRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Dich vu kiem tra va luu tru Idempotency-Key cho yeu cau thanh toan / dat hang.
 */
@Service
public class IdempotencyService {

    private final IdempotencyRecordRepository recordRepository;
    private final ObjectMapper objectMapper;

    public IdempotencyService(IdempotencyRecordRepository recordRepository, ObjectMapper objectMapper) {
        this.recordRepository = recordRepository;
        this.objectMapper = objectMapper;
    }

    public Optional<OrderConfirmationDto> findExisting(String idempotencyKey, CheckoutRequest request) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            return Optional.empty();
        }
        String key = idempotencyKey.trim();
        Optional<IdempotencyRecord> found = recordRepository.findByIdempotencyKey(key);
        if (found.isEmpty()) {
            return Optional.empty();
        }
        IdempotencyRecord record = found.get();
        String incomingHash = hashRequest(request);
        if (!record.getRequestHash().equals(incomingHash)) {
            throw new IdempotencyConflictException(
                    "Idempotency-Key '" + key + "' đã được dùng cho một yêu cầu đặt hàng khác.");
        }
        try {
            return Optional.of(objectMapper.readValue(record.getResponseBody(), OrderConfirmationDto.class));
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Không thể đọc kết quả idempotency đã lưu", ex);
        }
    }

    public void save(String idempotencyKey, CheckoutRequest request, OrderConfirmationDto response) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            return;
        }
        try {
            IdempotencyRecord record = new IdempotencyRecord();
            record.setIdempotencyKey(idempotencyKey.trim());
            record.setUserEmail(request.customerEmail() != null ? request.customerEmail().trim().toLowerCase() : "");
            record.setRequestHash(hashRequest(request));
            record.setResponseStatus(201);
            record.setResponseBody(objectMapper.writeValueAsString(response));
            recordRepository.save(record);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Không thể tuần tự hóa kết quả idempotency", ex);
        }
    }

    private String hashRequest(CheckoutRequest req) {
        String canonical = (req.customerEmail() != null ? req.customerEmail().trim().toLowerCase() : "")
                + "|" + req.items()
                + "|" + req.province()
                + "|" + req.accessoryIds()
                + "|" + req.insuranceId()
                + "|" + req.promotionCode()
                + "|" + req.payFull()
                + "|" + req.paymentMethod();
        return AuthServiceImpl.sha256Hex(canonical);
    }
}
