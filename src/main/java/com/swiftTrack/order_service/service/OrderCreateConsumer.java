package com.swiftTrack.order_service.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.swiftTrack.order_service.dto.OrderRequest;
import com.swiftTrack.order_service.entity.Order;
import com.swiftTrack.order_service.entity.OutboxEvent;
import com.swiftTrack.order_service.repository.OrderRepository;
import com.swiftTrack.order_service.repository.OutboxEventRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class OrderCreateConsumer {

    private final OrderRepository orderRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    public OrderCreateConsumer(OrderRepository orderRepository, OutboxEventRepository outboxEventRepository,
                               ObjectMapper objectMapper) {
        this.orderRepository = orderRepository;
        this.outboxEventRepository = outboxEventRepository;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "${kafka.topic.order-create}", groupId = "order-service")
    public void consume(String message) {
        try{
            OrderRequest req = objectMapper.readValue(message, OrderRequest.class);
            //save to the order table
            Order order = new Order();
            order.setClientId(req.getClientId());
            order.setTotal(req.getTotal());
            orderRepository.save(order);

            //save to the outbox table
            OutboxEvent outboxEvent = new OutboxEvent();
            outboxEvent.setTopic("order-event");
            outboxEvent.setKey(order.getOrderId());
            outboxEvent.setPayload(message);
            outboxEventRepository.save(outboxEvent);

            System.out.println("✅ Order persisted and outbox event saved: " + order.getOrderId());

        }catch (Exception e){
            System.err.println("❌ Failed to consume order-create event: " + e.getMessage());
        }
    }

}
