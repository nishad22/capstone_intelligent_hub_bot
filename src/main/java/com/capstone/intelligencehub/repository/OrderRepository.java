package com.capstone.intelligencehub.repository;

import com.capstone.intelligencehub.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Find an order by its business-facing orderId (e.g. "ORD-1042").
     * Used by the AI Tool to look up real-time order status.
     */
    @Query("SELECT o FROM Order o " +
           "JOIN FETCH o.customer " +
           "JOIN FETCH o.product " +
           "WHERE o.orderId = :orderId")
    Optional<Order> findByOrderId(@Param("orderId") String orderId);
}
