package com.capstone.intelligencehub.service;

import com.capstone.intelligencehub.entity.Order;
import com.capstone.intelligencehub.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;

    /**
     * Called by the AI Tool "findOrderStatus".
     *
     * @param orderId business-level ID such as "ORD-1042"
     * @return human-readable status string ready for the LLM to relay
     */
    public String findOrderStatus(String orderId) {
        log.info("Tool invoked → findOrderStatus({})", orderId);

        Optional<Order> orderOpt = orderRepository.findByOrderId(orderId);

        if (orderOpt.isEmpty()) {
            return String.format("No order found with ID '%s'. Please verify the order ID.", orderId);
        }

        Order order = orderOpt.get();
        return String.format(
            "Order %s for customer '%s' (product: '%s') is currently %s. " +
            "Ordered on: %s. Estimated delivery: %s.",
            order.getOrderId(),
            order.getCustomer().getName(),
            order.getProduct().getName(),
            order.getStatus(),
            order.getOrderDate(),
            order.getEstimatedDelivery() != null ? order.getEstimatedDelivery() : "N/A"
        );
    }
}
