package com.logitrack.delivery.publisher;

import com.logitrack.delivery.dto.DeliveryEvent;

public interface DeliveryEventPublisher {
    void publishAssigned(DeliveryEvent event);
}
