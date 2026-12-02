package com.travellersfoodbox.kitchen.controller;

import com.travellersfoodbox.kitchen.dto.OrderResponse;
import com.travellersfoodbox.kitchen.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/dev/orders")
public class DevPaymentController {

    private final OrderService orderService;

    public DevPaymentController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/{id}/pay")
    public ResponseEntity<OrderResponse> simulatePayment(@PathVariable UUID id) {
        return ResponseEntity.ok(orderService.markAsPaidInDevelopment(id));
    }
}
