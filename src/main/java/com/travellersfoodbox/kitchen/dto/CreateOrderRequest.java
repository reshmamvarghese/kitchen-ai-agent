package com.travellersfoodbox.kitchen.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record CreateOrderRequest(
        @NotBlank(message = "customerName is required") String customerName,
        @NotBlank(message = "whatsappNumber is required") String whatsappNumber,
        @NotBlank(message = "station is required") String station,
        @NotBlank(message = "trainNumber is required") String trainNumber,
        @NotNull(message = "travelDate is required") LocalDate travelDate,
        @NotNull(message = "stationArrivalTime is required") LocalTime stationArrivalTime,
        @NotEmpty(message = "at least one order item is required") List<@NotNull @Valid OrderItemRequest> items) {
}
