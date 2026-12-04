package com.motoshop.pattern.structural.bridge;

import com.motoshop.model.entity.User;
import com.motoshop.model.enums.NotificationChannel;
import com.motoshop.repository.NotificationRepository;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;
import java.util.UUID;

/**
 * ConcreteImplementor gui SMS thuc te qua REST SMS Gateway (RestClient).
 */
@Component
public class SmsChannel extends AbstractPersistentMessageChannel {

    private final RestClient restClient;
    private final String apiUrl;
    private final String apiKey;
    private final String sender;

    public SmsChannel(NotificationRepository notificationRepository,
                      RestClient restClient,
                      @Value("${motoshop.sms.api-url:}") String apiUrl,
                      @Value("${motoshop.sms.api-key:}") String apiKey,
                      @Value("${motoshop.sms.sender:MotoShop}") String sender) {
        super(notificationRepository);
        this.restClient = restClient;
        this.apiUrl = apiUrl != null ? apiUrl.trim() : "";
        this.apiKey = apiKey != null ? apiKey.trim() : "";
        this.sender = sender != null ? sender.trim() : "MotoShop";
    }

    @Override
    public NotificationChannel getChannelType() {
        return NotificationChannel.SMS;
    }

    @Override
    protected DispatchResult dispatch(User recipient, String title, String content, Logger log) {
        if (recipient.getPhone() == null || recipient.getPhone().isBlank()) {
            return new DispatchResult("NO_PHONE", null);
        }
        if (apiUrl.isBlank()) {
            log.warn("SMS Gateway chưa được cấu hình (SMS_API_URL trống); bỏ qua gửi SMS tới {}", recipient.getPhone());
            return new DispatchResult("SMS_NOT_CONFIGURED", null);
        }

        try {
            Map<String, Object> payload = Map.of(
                    "to", recipient.getPhone(),
                    "sender", sender,
                    "message", title + ": " + content
            );
            restClient.post()
                    .uri(apiUrl)
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", apiKey.isBlank() ? "" : "Bearer " + apiKey)
                    .body(payload)
                    .retrieve()
                    .toBodilessEntity();

            String msgId = "SMS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            log.info("Đã gửi SMS tới {} (messageId={})", recipient.getPhone(), msgId);
            return new DispatchResult("SENT", msgId);
        } catch (Exception ex) {
            log.error("Gửi SMS thất bại tới {}: {}", recipient.getPhone(), ex.getMessage());
            return new DispatchResult("FAILED", null);
        }
    }
}
