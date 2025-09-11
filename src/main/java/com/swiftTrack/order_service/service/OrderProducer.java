package com.swiftTrack.order_service.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.swiftTrack.order_service.dto.OrderRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class OrderProducer {
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String topic;

    public OrderProducer(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper,
                         @Value("${kafka.topic.order-create}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.topic = topic;
    }

    public void publishOrder(OrderRequest orderRequest) throws Exception {
        String payload = objectMapper.writeValueAsString(orderRequest);
        kafkaTemplate.send(topic, UUID.randomUUID().toString(), payload);
        System.out.println("Published order create event :" + payload);
    }

}
