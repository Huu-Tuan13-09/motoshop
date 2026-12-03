package com.motoshop.pattern.behavioral.command;

import java.math.BigDecimal;

/**
 * Cau truc du lieu chuan luu payload_before va payload_after dang JSON trong admin_action_log.
 */
public record CommandPayload(
        Long targetId,
        String targetLabel,
        BigDecimal price,
        Integer stockQty,
        String status
) {
}
