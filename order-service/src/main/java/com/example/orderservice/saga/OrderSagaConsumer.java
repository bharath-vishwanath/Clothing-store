package com.example.orderservice.saga;

import com.example.orderservice.model.Order;
import com.example.orderservice.repository.OrderRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrderSagaConsumer {

    private final OrderRepository orderRepository;

    public OrderSagaConsumer(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }
    private final ObjectMapper objectMapper = new ObjectMapper();

    @KafkaListener(topics = "inventory-events", groupId = "order-group")
    @Transactional
    public void consumeInventoryEvent(String message) {
        try {
            JsonNode event = objectMapper.readTree(message);
            Long orderId = event.get("orderId").asLong();
            String inventoryStatus = event.get("inventoryStatus").asText();

            Order order = orderRepository.findById(orderId).orElse(null);
            if (order != null) {
                if ("RESERVED".equals(inventoryStatus)) {
                    order.setStatus("CONFIRMED");
                } else if ("FAILED".equals(inventoryStatus)) {
                    order.setStatus("CANCELLED");
                }
                orderRepository.save(order);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
