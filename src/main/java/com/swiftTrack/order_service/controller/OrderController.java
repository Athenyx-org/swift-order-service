package com.swiftTrack.order_service.controller;

import com.swiftTrack.order_service.dto.OrderRequest;
import com.swiftTrack.order_service.entity.Order;
import com.swiftTrack.order_service.service.OrderProducer;
import com.swiftTrack.order_service.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;
    private final OrderProducer orderProducer;

    public OrderController(OrderService orderService, OrderProducer orderProducer) {
        this.orderService = orderService;
        this.orderProducer = orderProducer;
    }

    @PostMapping("/create")
    public ResponseEntity<?> createOrder(@RequestBody OrderRequest request) {
        try {
            orderProducer.publishOrder(request);
            return ResponseEntity.accepted().body("Order created successfully");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error publishing order event");
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getOrder(@PathVariable String id) {
        return orderService.orderRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

}
