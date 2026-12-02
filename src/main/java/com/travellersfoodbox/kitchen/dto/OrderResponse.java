package com.travellersfoodbox.kitchen.dto;

import com.travellersfoodbox.kitchen.entity.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public record OrderResponse(
        UUID id,
        String customerName,
        String whatsappNumber,
        String station,
        String trainNumber,
        LocalDate travelDate,
        LocalTime stationArrivalTime,
        List<OrderItemResponse> items,
        BigDecimal totalAmount,
        OrderStatus status,
        Instant createdAt,
        String paymentLink,
        Instant paymentLinkExpiresAt) {
}
