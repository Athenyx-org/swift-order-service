package com.swiftTrack.order_service.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.Instant;

@Entity
@Table(name = "outbox_events")
@Data
public class OutboxEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String topic;

    private String key;

    @Column(columnDefinition = "TEXT")
    private String payload;

    private String status = "PENDING";

    private int attempts = 0;

    private Instant createdAt = Instant.now();

    private Instant updatedAt = Instant.now();
}
