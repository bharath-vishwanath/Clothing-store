package com.example.productservice.saga;

import com.example.productservice.model.Product;
import com.example.productservice.repository.ProductRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

@Service
@RequiredArgsConstructor
public class ProductSagaConsumer {

    private final ProductRepository productRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ProductSagaConsumer(ProductRepository productRepository, KafkaTemplate<String, String> kafkaTemplate) {
        this.productRepository = productRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @KafkaListener(topics = "order-events", groupId = "product-group")
    @Transactional
    public void consumeOrderEvent(String message) {
        try {
            JsonNode event = objectMapper.readTree(message);
            Long orderId = event.get("orderId").asLong();
            String status = event.get("status").asText();

            if ("PENDING".equals(status)) {
                // In a real scenario, the event should contain the requested items.
                // Since this is a minimal example, we will assume an event payload with an array of items.
                // For simplicity, we assume one product deduction or a list of items passed.
                // If OptimisticLockingException is thrown by Hibernate during save(), it catches below.
                
                // Mock logic: deduct stock here
                // Product p = productRepository.findById(...).orElseThrow();
                // p.setStockQuantity(p.getStockQuantity() - reqQty);
                // productRepository.save(p);
                
                // For demonstration, emitting success
                String successEvent = String.format("{\"orderId\": %d, \"inventoryStatus\": \"RESERVED\"}", orderId);
                kafkaTemplate.send("inventory-events", String.valueOf(orderId), successEvent);
            }
        } catch (ObjectOptimisticLockingFailureException e) {
            // Optimistic Locking failed! Another transaction updated this product first.
            handleFailure(message);
        } catch (Exception e) {
            // Out of stock or other error
            handleFailure(message);
        }
    }

    private void handleFailure(String message) {
        try {
            JsonNode event = objectMapper.readTree(message);
            Long orderId = event.get("orderId").asLong();
            String failEvent = String.format("{\"orderId\": %d, \"inventoryStatus\": \"FAILED\"}", orderId);
            kafkaTemplate.send("inventory-events", String.valueOf(orderId), failEvent);
        } catch (Exception ignored) {}
    }
}
