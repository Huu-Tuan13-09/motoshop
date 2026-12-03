package com.motoshop.pattern.behavioral.command;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Lop co so chia se logic tuan tu hoa payload JSON va luu trang thai truoc/sau cho cac AdminCommand.
 */
abstract class AbstractAdminCommand implements AdminCommand {

    private static final ObjectMapper DEFAULT_MAPPER = new ObjectMapper();

    private String payloadBefore;
    private String payloadAfter;

    protected void recordPayloads(CommandPayload before, CommandPayload after) {
        this.payloadBefore = serialize(before);
        this.payloadAfter = serialize(after);
    }

    protected static String serialize(CommandPayload payload) {
        try {
            return DEFAULT_MAPPER.writeValueAsString(payload);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Không thể tuần tự hóa payload lệnh quản trị.", ex);
        }
    }

    protected static CommandPayload deserialize(ObjectMapper mapper, String json) {
        try {
            ObjectMapper effective = mapper != null ? mapper : DEFAULT_MAPPER;
            return effective.readValue(json, CommandPayload.class);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Không thể đọc payload lệnh từ nhật ký.", ex);
        }
    }

    @Override
    public String getPayloadBefore() {
        return payloadBefore;
    }

    @Override
    public String getPayloadAfter() {
        return payloadAfter;
    }
}
