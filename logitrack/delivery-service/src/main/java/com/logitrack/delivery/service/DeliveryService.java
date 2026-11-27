package com.logitrack.delivery.service;

import com.logitrack.delivery.dto.DeliveryEvent;
import com.logitrack.delivery.dto.DeliveryResponse;
import com.logitrack.delivery.dto.OrderEvent;
import com.logitrack.delivery.entity.Delivery;
import com.logitrack.delivery.entity.Driver;
import com.logitrack.delivery.exception.DeliveryNotFoundException;
import com.logitrack.delivery.publisher.DeliveryEventPublisher;
import com.logitrack.delivery.repository.DeliveryRepository;
import com.logitrack.delivery.repository.DriverRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class DeliveryService {

    private static final Logger log = LoggerFactory.getLogger(DeliveryService.class);

    private final DeliveryRepository deliveryRepository;
    private final DriverRepository driverRepository;
    private final DeliveryEventPublisher publisher;

    public DeliveryService(DeliveryRepository deliveryRepository, DriverRepository driverRepository,
                           DeliveryEventPublisher publisher) {
        this.deliveryRepository = deliveryRepository;
        this.driverRepository = driverRepository;
        this.publisher = publisher;
    }

    /**
     * Chamado quando o evento order-created chega. Atribui o entregador ativo com menos entregas.
     * Idempotente: uma mensagem reentregue não cria uma segunda entrega para o mesmo pedido.
     */
    @Transactional
    public void assignDriver(OrderEvent event) {
        if (deliveryRepository.existsByOrderId(event.orderId())) {
            log.warn("Pedido {} já possui entrega, evento ignorado", event.orderId());
            return;
        }

        Optional<Driver> chosen = driverRepository.findByActiveTrue().stream()
                .min(Comparator.comparingLong(d -> deliveryRepository.countByDriverId(d.getId())));

        if (chosen.isEmpty()) {
            deliveryRepository.save(Delivery.pending(event.orderId()));
            log.warn("Nenhum entregador ativo disponível: pedido {} ficou pendente", event.orderId());
            return;
        }

        Driver driver = chosen.get();
        deliveryRepository.save(Delivery.assigned(event.orderId(), driver.getId()));
        publisher.publishAssigned(new DeliveryEvent(event.orderId(), String.valueOf(driver.getId()),
                driver.getName(), "DELIVERY_ASSIGNED", Instant.now()));
        log.info("Pedido {} atribuído ao entregador {}", event.orderId(), driver.getName());
    }

    @Transactional(readOnly = true)
    public List<DeliveryResponse> list() {
        return deliveryRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt")).stream()
                .map(DeliveryResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public DeliveryResponse findByOrderId(String orderId) {
        return deliveryRepository.findByOrderId(orderId).map(DeliveryResponse::from)
                .orElseThrow(() -> new DeliveryNotFoundException("Nenhuma entrega encontrada para o pedido " + orderId));
    }
}
