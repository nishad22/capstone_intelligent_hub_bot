package com.capstone.intelligencehub.service;

import com.capstone.intelligencehub.tools.AgentTools;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AgentService {

    private final ChatModel chatModel;
    private final AgentTools agentTools;

    private static final String SYSTEM_PROMPT = """
        You are an intelligent Technical Support Co-Pilot for our company.
        You have access to two tools:

        1. findOrderStatus(orderId)
           — Use this when the user asks about the status of an order.
           — Extract the order ID from the user's message (format: ORD-XXXX).

        2. searchProductManual(query)
           — Use this when the user asks how-to, troubleshooting, or technical questions.
           — Formulate a concise search query from the user's question.

        Rules:
        - ALWAYS use the appropriate tool before answering; do NOT guess.
        - You MAY call BOTH tools in a single response if the question requires it.
        - If a tool returns no results, honestly say "I don't have that information."
        - Be concise, professional, and friendly.
        - Never fabricate order details or technical specifications.
        """;

    public String chat(String userMessage) {
        log.info("Agent received message: {}", userMessage);

        String reply = ChatClient.builder(chatModel)
            .build()
            .prompt()
            .system(SYSTEM_PROMPT)
            .user(userMessage)
            .tools(agentTools)
            .call()
            .content();

        log.info("Agent replied: {}", reply);
        return reply;
    }
}
