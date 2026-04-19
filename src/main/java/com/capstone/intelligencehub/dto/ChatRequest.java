package com.capstone.intelligencehub.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Inbound payload for POST /api/chat
 */
@Data
public class ChatRequest {

    @NotBlank(message = "message must not be blank")
    private String message;

    /** Optional: pass a conversation ID to maintain session context */
    private String conversationId;
}
