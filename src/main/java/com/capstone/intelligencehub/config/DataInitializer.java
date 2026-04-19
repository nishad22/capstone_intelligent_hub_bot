package com.capstone.intelligencehub.config;

import com.capstone.intelligencehub.entity.Customer;
import com.capstone.intelligencehub.entity.Order;
import com.capstone.intelligencehub.entity.Product;
import com.capstone.intelligencehub.repository.CustomerRepository;
import com.capstone.intelligencehub.repository.OrderRepository;
import com.capstone.intelligencehub.repository.ProductRepository;
import com.capstone.intelligencehub.service.PdfIngestionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final PdfIngestionService pdfIngestionService;

    @Bean
    public CommandLineRunner seedData() {
        return args -> {

            // ── 1. Seed relational data (idempotent) ─────────────────────────
            if (customerRepository.count() == 0) {
                log.info("Seeding sample customers, products, and orders...");

                Customer alice = customerRepository.save(Customer.builder()
                    .name("Alice Johnson").email("alice@example.com").phone("+1-555-0101").build());

                Customer bob = customerRepository.save(Customer.builder()
                    .name("Bob Smith").email("bob@example.com").phone("+1-555-0102").build());

                Product router = productRepository.save(Product.builder()
                    .name("SmartRouter X500").description("Dual-band WiFi 6 router")
                    .price(149.99).stockQuantity(50).build());

                Product camera = productRepository.save(Product.builder()
                    .name("SecureCam Pro").description("4K indoor/outdoor IP camera")
                    .price(89.99).stockQuantity(120).build());

                orderRepository.save(Order.builder()
                    .orderId("ORD-1001").customer(alice).product(router)
                    .status(Order.OrderStatus.SHIPPED)
                    .orderDate(LocalDateTime.now().minusDays(5))
                    .estimatedDelivery(LocalDateTime.now().plusDays(2)).build());

                orderRepository.save(Order.builder()
                    .orderId("ORD-1002").customer(bob).product(camera)
                    .status(Order.OrderStatus.DELIVERED)
                    .orderDate(LocalDateTime.now().minusDays(10))
                    .estimatedDelivery(LocalDateTime.now().minusDays(3)).build());

                orderRepository.save(Order.builder()
                    .orderId("ORD-1003").customer(alice).product(camera)
                    .status(Order.OrderStatus.PENDING)
                    .orderDate(LocalDateTime.now().minusHours(2))
                    .estimatedDelivery(LocalDateTime.now().plusDays(7)).build());

                log.info("Sample data seeded successfully.");
            } else {
                log.info("Database already contains data — skipping seed.");
            }

            // ── 2. Ingest PDFs into PGVector (idempotent via deduplication) ──
            try {
                pdfIngestionService.ingestAllPdfs();
            } catch (Exception e) {
                // Non-fatal: app still starts even if no PDFs are present
                log.warn("PDF ingestion skipped or failed at startup: {}", e.getMessage());
            }
        };
    }
}
