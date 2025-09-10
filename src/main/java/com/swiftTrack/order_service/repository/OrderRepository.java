package com.swiftTrack.order_service.repository;

import com.swiftTrack.order_service.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, String> {
}
