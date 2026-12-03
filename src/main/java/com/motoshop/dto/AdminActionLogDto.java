package com.motoshop.dto;

import java.time.LocalDateTime;

/**
 * Dong du lieu nhat ky thao tac Admin ho tro hoan tac qua Command.
 */
public record AdminActionLogDto(
        Long id,
        String adminEmail,
        String adminName,
        String commandType,
        String description,
        String payloadBefore,
        String payloadAfter,
        LocalDateTime executedAt,
        boolean undone
) {
}
