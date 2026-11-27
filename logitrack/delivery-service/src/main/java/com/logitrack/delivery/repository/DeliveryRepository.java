package com.logitrack.delivery.repository;

import com.logitrack.delivery.entity.Delivery;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
    Optional<Delivery> findByOrderId(String orderId);

    boolean existsByOrderId(String orderId);

    long countByDriverId(Long driverId);
}
