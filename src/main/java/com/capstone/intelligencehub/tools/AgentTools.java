package com.capstone.intelligencehub.tools;

import com.capstone.intelligencehub.service.OrderService;
import com.capstone.intelligencehub.service.ProductManualService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

/**
 * AgentTools exposes both tools to the Spring AI framework via @Tool.
 *
 * The correct package is org.springframework.ai.tool.annotation.Tool
 * available from Spring AI 1.0.0-M6 onwards.
 *
 * The LLM reads the @Tool description strings to decide which tool to
 * invoke and with what arguments — fully autonomously.
 */
@Component
@RequiredArgsConstructor
public class AgentTools {

    private final OrderService orderService;
    private final ProductManualService productManualService;

    /**
     * Tool A — Structured Data (SQL)
     */
    @Tool(description = "Fetches the real-time status of a customer order from the database. " +
                        "Use when the user mentions an order ID or asks about their order status. " +
                        "The orderId format is ORD-XXXX (e.g. ORD-1042).")
    public String findOrderStatus(String orderId) {
        return orderService.findOrderStatus(orderId);
    }

    /**
     * Tool B — Unstructured Data (Vector DB / RAG)
     */
    @Tool(description = "Searches the product manuals and technical documentation for relevant information. " +
                        "Use when the user asks how-to questions, troubleshooting steps, specifications, " +
                        "or any product-related technical information.")
    public String searchProductManual(String query) {
        return productManualService.searchProductManual(query);
    }
}
