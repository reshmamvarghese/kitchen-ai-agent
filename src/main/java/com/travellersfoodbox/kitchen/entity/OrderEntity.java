package com.travellersfoodbox.kitchen.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "food_orders")
public class OrderEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String customerName;

    @Column(nullable = false)
    private String whatsappNumber;

    @Column(nullable = false)
    private String station;

    @Column(nullable = false)
    private String trainNumber;

    @Column(nullable = false)
    private LocalDate travelDate;

    @Column(nullable = false)
    private LocalTime stationArrivalTime;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    @Column(length = 500)
    private String paymentLink;

    private Instant paymentLinkExpiresAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("id ASC")
    private List<OrderItemEntity> items = new ArrayList<>();

    protected OrderEntity() {
        // Required by JPA.
    }

    public OrderEntity(String customerName, String whatsappNumber, String station, String trainNumber,
                       LocalDate travelDate, LocalTime stationArrivalTime, Instant createdAt,
                       BigDecimal totalAmount, OrderStatus status, String paymentLink,
                       Instant paymentLinkExpiresAt) {
        this.customerName = customerName;
        this.whatsappNumber = whatsappNumber;
        this.station = station;
        this.trainNumber = trainNumber;
        this.travelDate = travelDate;
        this.stationArrivalTime = stationArrivalTime;
        this.createdAt = createdAt;
        this.totalAmount = totalAmount;
        this.status = status;
        this.paymentLink = paymentLink;
        this.paymentLinkExpiresAt = paymentLinkExpiresAt;
    }

    public void addItem(OrderItemEntity item) {
        item.setOrder(this);
        this.items.add(item);
    }

    public UUID getId() { return id; }
    public String getCustomerName() { return customerName; }
    public String getWhatsappNumber() { return whatsappNumber; }
    public String getStation() { return station; }
    public String getTrainNumber() { return trainNumber; }
    public LocalDate getTravelDate() { return travelDate; }
    public LocalTime getStationArrivalTime() { return stationArrivalTime; }
    public Instant getCreatedAt() { return createdAt; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public OrderStatus getStatus() { return status; }
    public String getPaymentLink() { return paymentLink; }
    public Instant getPaymentLinkExpiresAt() { return paymentLinkExpiresAt; }
    public List<OrderItemEntity> getItems() { return items; }

    public void setStatus(OrderStatus status) { this.status = status; }
    public void setPaymentLink(String paymentLink) { this.paymentLink = paymentLink; }
}
