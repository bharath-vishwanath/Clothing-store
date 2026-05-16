package com.example.orderservice.service;

import com.example.orderservice.model.*;
import com.example.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final RestTemplate restTemplate;

    public OrderService(OrderRepository orderRepository, KafkaTemplate<String, Object> kafkaTemplate, RestTemplate restTemplate) {
        this.orderRepository = orderRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.restTemplate = restTemplate;
    }

    @Transactional
    public Order createOrder(OrderRequest request) {
        Order order = new Order();
        order.setUserId(request.getUserId());
        order.setOrderDate(LocalDateTime.now());
        order.setStatus("PENDING");

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderRequest.OrderItemRequest itemReq : request.getItems()) {
            // Synchronous REST call to Product Service to check stock
            String productUrl = "http://localhost:8082/api/products/" + itemReq.getProductId();
            ResponseEntity<Map> response;
            try {
                response = restTemplate.getForEntity(productUrl, Map.class);
            } catch (Exception e) {
                throw new RuntimeException("Failed to fetch product details. Service might be down.");
            }

            Map<String, Object> productData = response.getBody();
            if (productData == null) {
                throw new RuntimeException("Product not found");
            }

            Integer stock = (Integer) productData.get("stockQuantity");
            if (stock < itemReq.getQuantity()) {
                throw new RuntimeException("Insufficient stock for product " + productData.get("name"));
            }

            BigDecimal price = new BigDecimal(productData.get("price").toString());

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProductId(itemReq.getProductId());
            orderItem.setQuantity(itemReq.getQuantity());
            orderItem.setPriceAtPurchase(price);

            order.getItems().add(orderItem);

            BigDecimal itemTotal = price.multiply(new BigDecimal(itemReq.getQuantity()));
            totalAmount = totalAmount.add(itemTotal);
        }

        order.setTotalAmount(totalAmount);
        Order savedOrder = orderRepository.save(order);
        
        // SAGA Event Publishing - Requesting Inventory Deduction
        String eventPayload = String.format("{\"orderId\": %d, \"userId\": %d, \"status\": \"PENDING\"}", savedOrder.getId(), request.getUserId());
        kafkaTemplate.send("order-events", String.valueOf(savedOrder.getId()), eventPayload);
        
        return savedOrder;
    }

    public List<Order> getUserOrders(Long userId) {
        return orderRepository.findByUserId(userId);
    }
}
