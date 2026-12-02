package com.travellersfoodbox.kitchen.service;

import com.travellersfoodbox.kitchen.dto.CreateOrderRequest;
import com.travellersfoodbox.kitchen.dto.OrderItemRequest;
import com.travellersfoodbox.kitchen.exception.BusinessRuleException;
import com.travellersfoodbox.kitchen.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    private static final ZoneId INDIA_ZONE = ZoneId.of("Asia/Kolkata");
    private static final Instant FIXED_NOW = Instant.parse("2026-12-02T04:00:00Z"); // 09:30 IST

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private TelegramNotificationService telegramNotificationService;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        lenient().when(orderRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        orderService = new OrderService(
                orderRepository,
                new MenuService(),
                telegramNotificationService,
                Clock.fixed(FIXED_NOW, INDIA_ZONE),
                true,
                new BigDecimal("120.00"),
                30,
                80
        );
    }

    @Test
    void acceptsOrderAtMinimumAmountAndExactlyEightyMinuteLeadTime() {
        CreateOrderRequest request = request(
                LocalDate.of(2026, 12, 2), LocalTime.of(10, 50), "SMVT", "Chicken Roll", 1);

        // 09:30 to 10:50 IST is exactly 80 minutes; the minimum total is exactly Rs. 120.
        org.junit.jupiter.api.Assertions.assertDoesNotThrow(() -> orderService.createOrder(request));
    }

    @Test
    void rejectsOrderBelowMinimumAmount() {
        CreateOrderRequest request = request(
                LocalDate.of(2026, 12, 3), LocalTime.of(18, 30), "SMVT", "Chapathi", 7);

        assertThrows(BusinessRuleException.class, () -> orderService.createOrder(request));
    }

    @Test
    void rejectsUnsupportedStation() {
        CreateOrderRequest request = request(
                LocalDate.of(2026, 12, 3), LocalTime.of(18, 30), "Bengaluru City", "Chicken Roll", 1);

        assertThrows(BusinessRuleException.class, () -> orderService.createOrder(request));
    }

    @Test
    void rejectsArrivalOnlySeventyNineMinutesAfterOrder() {
        CreateOrderRequest request = request(
                LocalDate.of(2026, 12, 2), LocalTime.of(10, 49), "SMVT", "Chicken Roll", 1);

        assertThrows(BusinessRuleException.class, () -> orderService.createOrder(request));
    }

    @Test
    void rejectsSameDayOrderAtNoonCutoff() {
        Clock noonClock = Clock.fixed(Instant.parse("2026-12-02T06:30:00Z"), INDIA_ZONE); // 12:00 IST
        OrderService noonService = new OrderService(
                orderRepository, new MenuService(), telegramNotificationService, noonClock,
                true, new BigDecimal("120.00"), 30, 80);
        CreateOrderRequest request = request(
                LocalDate.of(2026, 12, 2), LocalTime.of(14, 0), "SMVT", "Chicken Roll", 1);

        assertThrows(BusinessRuleException.class, () -> noonService.createOrder(request));
    }

    @Test
    void rejectsPastTravelDate() {
        CreateOrderRequest request = request(
                LocalDate.of(2026, 12, 1), LocalTime.of(18, 30), "SMVT", "Chicken Roll", 1);

        assertThrows(BusinessRuleException.class, () -> orderService.createOrder(request));
    }

    @Test
    void rejectsUnknownMenuItem() {
        CreateOrderRequest request = request(
                LocalDate.of(2026, 12, 3), LocalTime.of(18, 30), "SMVT", "Masala Dosa", 1);

        assertThrows(BusinessRuleException.class, () -> orderService.createOrder(request));
    }

    private CreateOrderRequest request(LocalDate date, LocalTime time, String station,
                                       String itemName, int quantity) {
        return new CreateOrderRequest(
                "Test Customer",
                "+910000000000",
                station,
                "12677",
                date,
                time,
                List.of(new OrderItemRequest(itemName, quantity))
        );
    }
}
