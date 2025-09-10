package com.swiftTrack.order_service.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "orders")
@Data
public class Order {
    @Id
    @Column(name = "order_id", updatable = false, nullable = false)
    private String orderId = UUID.randomUUID().toString();

    @Column(nullable = false)
    private String clientId;

    @Column(nullable = false)
    private double total;

    @Column(nullable = false)
    private String status = "CREATED";

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    @Column(nullable = false)
    private Instant updatedAt = Instant.now();
}
