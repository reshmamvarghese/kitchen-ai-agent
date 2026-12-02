package com.travellersfoodbox.kitchen.service;

import com.travellersfoodbox.kitchen.dto.CreateOrderRequest;
import com.travellersfoodbox.kitchen.dto.OrderItemRequest;
import com.travellersfoodbox.kitchen.dto.OrderItemResponse;
import com.travellersfoodbox.kitchen.dto.OrderResponse;
import com.travellersfoodbox.kitchen.entity.OrderEntity;
import com.travellersfoodbox.kitchen.entity.OrderItemEntity;
import com.travellersfoodbox.kitchen.entity.OrderStatus;
import com.travellersfoodbox.kitchen.exception.BusinessRuleException;
import com.travellersfoodbox.kitchen.exception.PaymentExpiredException;
import com.travellersfoodbox.kitchen.exception.ResourceNotFoundException;
import com.travellersfoodbox.kitchen.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class OrderService {

    private static final ZoneId INDIA_ZONE = ZoneId.of("Asia/Kolkata");
    private static final LocalTime SAME_DAY_CUTOFF = LocalTime.NOON;
    private static final Map<String, String> ALLOWED_STATIONS = Map.of(
            "smvt", "SMVT",
            "banaswadi", "Banaswadi",
            "kr puram", "KR Puram"
    );

    private final OrderRepository orderRepository;
    private final MenuService menuService;
    private final TelegramNotificationService telegramNotificationService;
    private final Clock clock;
    private final boolean devMode;
    private final BigDecimal minimumOrderAmount;
    private final long paymentLinkValidityMinutes;
    private final long minimumArrivalLeadMinutes;

    public OrderService(OrderRepository orderRepository,
                        MenuService menuService,
                        TelegramNotificationService telegramNotificationService,
                        Clock clock,
                        @Value("${app.dev-mode:true}") boolean devMode,
                        @Value("${app.minimum-order-amount:120.00}") BigDecimal minimumOrderAmount,
                        @Value("${app.payment-link-validity-minutes:30}") long paymentLinkValidityMinutes,
                        @Value("${app.minimum-arrival-lead-minutes:80}") long minimumArrivalLeadMinutes) {
        this.orderRepository = orderRepository;
        this.menuService = menuService;
        this.telegramNotificationService = telegramNotificationService;
        this.clock = clock;
        this.devMode = devMode;
        this.minimumOrderAmount = minimumOrderAmount;
        this.paymentLinkValidityMinutes = paymentLinkValidityMinutes;
        this.minimumArrivalLeadMinutes = minimumArrivalLeadMinutes;
    }

    public OrderResponse createOrder(CreateOrderRequest request) {
        Instant now = Instant.now(clock);
        validateTravelDateAndCutoff(request.travelDate(), now);
        validateArrivalTime(request.travelDate(), request.stationArrivalTime(), now);
        String canonicalStation = validateStation(request.station());

        List<OrderItemEntity> orderItems = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (OrderItemRequest requestedItem : request.items()) {
            if (requestedItem.quantity() < 1) {
                throw new BusinessRuleException("Quantity must be at least 1 for " + requestedItem.itemName());
            }
            var menuItem = menuService.findAvailableItem(requestedItem.itemName());
            BigDecimal lineTotal = menuItem.price().multiply(BigDecimal.valueOf(requestedItem.quantity()));
            total = total.add(lineTotal);
            orderItems.add(new OrderItemEntity(menuItem.name(), requestedItem.quantity(), menuItem.price(), lineTotal));
        }

        total = total.setScale(2);
        if (total.compareTo(minimumOrderAmount) < 0) {
            throw new BusinessRuleException("Minimum order value is Rs. " + minimumOrderAmount.toPlainString());
        }

        if (!devMode) {
            throw new IllegalStateException("Live payment integration is not configured yet. Enable APP_DEV_MODE for local testing.");
        }

        Instant linkExpiry = now.plus(Duration.ofMinutes(paymentLinkValidityMinutes));
        OrderEntity order = new OrderEntity(
                request.customerName().trim(),
                request.whatsappNumber().trim(),
                canonicalStation,
                request.trainNumber().trim(),
                request.travelDate(),
                request.stationArrivalTime(),
                now,
                total,
                OrderStatus.PENDING_PAYMENT,
                null,
                linkExpiry
        );
        orderItems.forEach(order::addItem);

        OrderEntity saved = orderRepository.save(order);
        // A development-only API endpoint simulates payment; it is not a customer-facing payment URL.
        String fakePaymentEndpoint = "http://localhost:8080/dev/orders/" + saved.getId() + "/pay";
        saved.setPaymentLink(fakePaymentEndpoint);
        saved = orderRepository.save(saved);
        return toResponse(saved, fakePaymentEndpoint);
    }

    public OrderResponse getOrder(UUID orderId) {
        OrderEntity order = orderRepository.findWithItemsById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
        return toResponse(order, order.getPaymentLink());
    }

    public OrderResponse markAsPaidInDevelopment(UUID orderId) {
        if (!devMode) {
            throw new IllegalStateException("Development payment simulation is disabled.");
        }

        OrderEntity order = orderRepository.findWithItemsById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));

        if (order.getStatus() == OrderStatus.PAID) {
            return toResponse(order, order.getPaymentLink());
        }
        if (order.getStatus() == OrderStatus.PAYMENT_EXPIRED) {
            throw new PaymentExpiredException("The payment link has expired. Create a new order.");
        }
        if (order.getPaymentLinkExpiresAt() == null || !Instant.now(clock).isBefore(order.getPaymentLinkExpiresAt())) {
            order.setStatus(OrderStatus.PAYMENT_EXPIRED);
            orderRepository.save(order);
            throw new PaymentExpiredException("The payment link has expired. Create a new order.");
        }

        order.setStatus(OrderStatus.PAID);
        OrderEntity saved = orderRepository.save(order);
        telegramNotificationService.sendPaidOrderAlert(saved);
        return toResponse(saved, saved.getPaymentLink());
    }

    private void validateTravelDateAndCutoff(java.time.LocalDate travelDate, Instant now) {
        LocalDateTime nowInIndia = LocalDateTime.ofInstant(now, INDIA_ZONE);
        if (travelDate.isBefore(nowInIndia.toLocalDate())) {
            throw new BusinessRuleException("Travel date cannot be in the past.");
        }

        LocalDateTime cutoff = travelDate.atTime(SAME_DAY_CUTOFF);
        if (!nowInIndia.isBefore(cutoff)) {
            throw new BusinessRuleException("Orders for this travel date close at 12:00 noon IST on that day.");
        }
    }

    private void validateArrivalTime(java.time.LocalDate travelDate, LocalTime arrivalTime, Instant now) {
        Instant arrivalInstant = LocalDateTime.of(travelDate, arrivalTime).atZone(INDIA_ZONE).toInstant();
        Instant earliestAllowed = now.plus(Duration.ofMinutes(minimumArrivalLeadMinutes));
        if (arrivalInstant.isBefore(earliestAllowed)) {
            throw new BusinessRuleException("Station arrival must be at least "
                    + minimumArrivalLeadMinutes + " minutes after the order is placed.");
        }
    }

    private String validateStation(String requestedStation) {
        String canonical = ALLOWED_STATIONS.get(requestedStation.trim().toLowerCase(java.util.Locale.ROOT));
        if (canonical == null) {
            throw new BusinessRuleException("Station must be SMVT, Banaswadi or KR Puram.");
        }
        return canonical;
    }

    private OrderResponse toResponse(OrderEntity order, String paymentLink) {
        List<OrderItemResponse> items = order.getItems().stream()
                .map(item -> new OrderItemResponse(item.getItemName(), item.getQuantity(),
                        item.getUnitPrice(), item.getLineTotal()))
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getCustomerName(),
                order.getWhatsappNumber(),
                order.getStation(),
                order.getTrainNumber(),
                order.getTravelDate(),
                order.getStationArrivalTime(),
                items,
                order.getTotalAmount(),
                order.getStatus(),
                order.getCreatedAt(),
                paymentLink,
                order.getPaymentLinkExpiresAt()
        );
    }
}
