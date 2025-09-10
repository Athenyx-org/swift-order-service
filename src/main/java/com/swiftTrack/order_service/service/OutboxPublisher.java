package com.swiftTrack.order_service.service;

import com.swiftTrack.order_service.entity.OutboxEvent;
import com.swiftTrack.order_service.repository.OutboxEventRepository;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OutboxPublisher {
    private final OutboxEventRepository outboxEventRepository;
    private final KafkaTemplate kafkaTemplate;

    public OutboxPublisher(OutboxEventRepository outboxEventRepository,
                           KafkaTemplate<String, String> kafkaTemplate) {
        this.outboxEventRepository = outboxEventRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Scheduled(fixedRate = 5000)
    public void publishPendingEvents() {
        System.out.println("Publishing outbox events");
        List<OutboxEvent> events = outboxEventRepository.findTop10ByStatusOrderByCreatedAtAsc("PENDING");
        System.out.println("events: " + events);
        for (OutboxEvent ev: events) {
            try {
                kafkaTemplate.send(ev.getTopic(), ev.getKey(), ev.getPayload());
                //debug
                System.out.println("Published event to topic " + ev.getTopic() + " with key " + ev.getKey());
                ev.setStatus("PUBLISHED");
            } catch (Exception e) {
                ev.setAttempts(ev.getAttempts() + 1);
                ev.setStatus("FAILED");
            }
            outboxEventRepository.save(ev);
        }
    }
}
