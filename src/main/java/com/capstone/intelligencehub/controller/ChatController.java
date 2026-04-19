package com.capstone.intelligencehub.controller;

import com.capstone.intelligencehub.dto.ChatRequest;
import com.capstone.intelligencehub.dto.ChatResponse;
import com.capstone.intelligencehub.service.AgentService;
import com.capstone.intelligencehub.tools.AgentTools;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final AgentService agentService;
    private final ChatModel chatModel;
    private final AgentTools agentTools;

    private static final String SYSTEM_PROMPT = """
        You are an intelligent Technical Support Co-Pilot for our company.
        You have access to two tools:

        1. findOrderStatus(orderId) — use when the user asks about order status.
        2. searchProductManual(query) — use for technical / how-to questions.

        ALWAYS use the appropriate tool before answering; do NOT guess.
        You MAY call BOTH tools if needed.
        If a tool returns no results, say "I don't have that information."
        Be concise, professional, and friendly.
        """;

    /**
     * POST /api/chat — standard JSON response
     */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE,
                 produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        String reply = agentService.chat(request.getMessage());

        return ResponseEntity.ok(ChatResponse.builder()
            .reply(reply)
            .build());
    }

    /**
     * POST /api/chat/stream — Server-Sent Events (token streaming)
     */
    @PostMapping(value = "/stream",
                 consumes = MediaType.APPLICATION_JSON_VALUE,
                 produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(@Valid @RequestBody ChatRequest request) {
        return ChatClient.builder(chatModel)
            .build()
            .prompt()
            .system(SYSTEM_PROMPT)
            .user(request.getMessage())
            .tools(agentTools)
            .stream()
            .content();
    }
}
