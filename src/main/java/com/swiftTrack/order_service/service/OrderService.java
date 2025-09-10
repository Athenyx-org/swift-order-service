package com.swiftTrack.order_service.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.swiftTrack.order_service.entity.Order;
import com.swiftTrack.order_service.entity.OutboxEvent;
import com.swiftTrack.order_service.repository.OrderRepository;
import com.swiftTrack.order_service.repository.OutboxEventRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    public final OrderRepository orderRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;
    private final String orderTopic;

    public OrderService(OrderRepository orderRepository, OutboxEventRepository outboxEventRepository,
                        ObjectMapper objectMapper, @Value("${kafka.topic.order}") String orderTopic) {
        this.orderRepository = orderRepository;
        this.outboxEventRepository = outboxEventRepository;
        this.objectMapper = objectMapper;
        this.orderTopic = orderTopic;
    }

    @Transactional
    public Order createOrder(Order order) throws Exception {
        Order saved = orderRepository.save(order);

        String payload = objectMapper.writeValueAsString(
                new OrderCreatedEvent(saved.getOrderId(), saved.getClientId(), saved.getTotal(), saved.getStatus())
        );

        OutboxEvent outboxEvent = new OutboxEvent();
        outboxEvent.setTopic(orderTopic);
        outboxEvent.setKey(saved.getOrderId());
        outboxEvent.setPayload(payload);
        outboxEventRepository.save(outboxEvent);

        return saved;
    }

    record OrderCreatedEvent(String orderId, String clientId, double total, String status) {}
}
