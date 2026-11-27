package com.logitrack.delivery.service;

import com.logitrack.delivery.dto.DeliveryEvent;
import com.logitrack.delivery.dto.OrderEvent;
import com.logitrack.delivery.entity.Delivery;
import com.logitrack.delivery.entity.DeliveryStatus;
import com.logitrack.delivery.entity.Driver;
import com.logitrack.delivery.exception.DeliveryNotFoundException;
import com.logitrack.delivery.publisher.DeliveryEventPublisher;
import com.logitrack.delivery.repository.DeliveryRepository;
import com.logitrack.delivery.repository.DriverRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DeliveryServiceTest {

    @Mock
    private DeliveryRepository deliveryRepository;

    @Mock
    private DriverRepository driverRepository;

    @Mock
    private DeliveryEventPublisher publisher;

    @InjectMocks
    private DeliveryService service;

    private OrderEvent event(String orderId) {
        return new OrderEvent(orderId, "c1", "ORDER_CREATED", "CRIADO", "A", "B", Instant.now());
    }

    @Test
    void atribuiOEntregadorComMenosEntregasEPublicaEvento() {
        when(deliveryRepository.existsByOrderId("o1")).thenReturn(false);
        when(driverRepository.findByActiveTrue()).thenReturn(List.of(
                new Driver(1L, "Carlos", true), new Driver(2L, "Marina", true)));
        when(deliveryRepository.countByDriverId(1L)).thenReturn(3L);
        when(deliveryRepository.countByDriverId(2L)).thenReturn(1L);

        service.assignDriver(event("o1"));

        ArgumentCaptor<Delivery> saved = ArgumentCaptor.forClass(Delivery.class);
        verify(deliveryRepository).save(saved.capture());
        assertEquals(2L, saved.getValue().getDriverId());
        assertEquals(DeliveryStatus.ATRIBUIDA, saved.getValue().getStatus());

        ArgumentCaptor<DeliveryEvent> published = ArgumentCaptor.forClass(DeliveryEvent.class);
        verify(publisher).publishAssigned(published.capture());
        assertEquals("Marina", published.getValue().driverName());
        assertEquals("DELIVERY_ASSIGNED", published.getValue().eventType());
    }

    @Test
    void eventoRepetidoNaoCriaSegundaEntrega() {
        when(deliveryRepository.existsByOrderId("o1")).thenReturn(true);

        service.assignDriver(event("o1"));

        verify(deliveryRepository, never()).save(any());
        verify(publisher, never()).publishAssigned(any());
    }

    @Test
    void semEntregadorAtivoAEntregaFicaPendenteESemEvento() {
        when(deliveryRepository.existsByOrderId("o1")).thenReturn(false);
        when(driverRepository.findByActiveTrue()).thenReturn(List.of());

        service.assignDriver(event("o1"));

        ArgumentCaptor<Delivery> saved = ArgumentCaptor.forClass(Delivery.class);
        verify(deliveryRepository).save(saved.capture());
        assertEquals(DeliveryStatus.PENDENTE_ENTREGADOR, saved.getValue().getStatus());
        verify(publisher, never()).publishAssigned(any());
    }

    @Test
    void consultarEntregaInexistenteLancaExcecao() {
        when(deliveryRepository.findByOrderId("x")).thenReturn(Optional.empty());

        assertThrows(DeliveryNotFoundException.class, () -> service.findByOrderId("x"));
    }
}
