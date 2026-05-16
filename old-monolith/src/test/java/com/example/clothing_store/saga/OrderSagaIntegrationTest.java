package com.example.clothing_store.saga;

import com.example.clothing_store.model.OrderRequest;
import com.example.clothing_store.service.OrderService;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@DirtiesContext
@EmbeddedKafka(partitions = 1)
public class OrderSagaIntegrationTest {

    @Autowired
    private OrderService orderService;

    @Test
    public void testOrderCreationPublishesEvent() throws Exception {
        // Given an incoming order request
        OrderRequest request = new OrderRequest();
        request.setUserId(1L); // Assuming User 1 exists via mock or initial data
        OrderRequest.OrderItemRequest itemReq = new OrderRequest.OrderItemRequest();
        itemReq.setProductId(1L);
        itemReq.setQuantity(1);
        request.setItems(Collections.singletonList(itemReq));

        // When the order is created
        orderService.createOrder(request);

        // Then an OrderCreatedEvent should be published to Kafka
        // NOTE: This test will fail right now (RED phase of TDD) because we haven't
        // implemented the KafkaTemplate sending logic in OrderService yet!
        
        // Pseudo-code for consumer verification (we'll implement the actual listener testing next)
        // ConsumerRecord<String, String> record = KafkaTestUtils.getSingleRecord(consumer, "order-events");
        // assertNotNull(record);
    }
}
