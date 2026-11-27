package com.logitrack.delivery.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "deliveries")
public class Delivery {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String orderId;

    private Long driverId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private DeliveryStatus status;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    private Instant assignedAt;

    protected Delivery() {
    }

    public static Delivery assigned(String orderId, Long driverId) {
        Delivery d = new Delivery();
        d.orderId = orderId;
        d.driverId = driverId;
        d.status = DeliveryStatus.ATRIBUIDA;
        d.assignedAt = Instant.now();
        return d;
    }

    public static Delivery pending(String orderId) {
        Delivery d = new Delivery();
        d.orderId = orderId;
        d.status = DeliveryStatus.PENDENTE_ENTREGADOR;
        return d;
    }

    public Long getId() { return id; }
    public String getOrderId() { return orderId; }
    public Long getDriverId() { return driverId; }
    public DeliveryStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getAssignedAt() { return assignedAt; }
}
