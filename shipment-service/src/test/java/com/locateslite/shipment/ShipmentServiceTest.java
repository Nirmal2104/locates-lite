package com.locateslite.shipment;

import com.locateslite.shipment.dto.*;
import com.locateslite.shipment.entity.Shipment;
import com.locateslite.shipment.enums.ShipmentStatus;
import com.locateslite.shipment.exception.*;
import com.locateslite.shipment.producer.ShipmentEventProducer;
import com.locateslite.shipment.repository.ShipmentRepository;
import com.locateslite.shipment.service.ShipmentService;
import org.junit.jupiter.api.*;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ShipmentServiceTest {
    private final ShipmentRepository repo = mock(ShipmentRepository.class);
    private final ShipmentEventProducer producer = mock(ShipmentEventProducer.class);
    private final ShipmentService service = new ShipmentService(repo, producer);

    @AfterEach
    void clearSynchronization() {
        if (TransactionSynchronizationManager.isSynchronizationActive())
            TransactionSynchronizationManager.clearSynchronization();
    }

    @Test
    void creationPublishesOnlyAfterCommit() {
        TransactionSynchronizationManager.initSynchronization();
        when(repo.save(any(Shipment.class))).thenAnswer(invocation -> {
            Shipment s = invocation.getArgument(0);
            s.onCreate();
            return s;
        });
        var response = service.createShipment(new CreateShipmentRequest("Alice", "Bob", "Pune", "Mumbai"));
        assertTrue(response.trackingNumber().startsWith("LOC-"));
        assertEquals(ShipmentStatus.CREATED, response.status());
        verifyNoInteractions(producer);
        TransactionSynchronizationManager.getSynchronizations()
                .forEach(sync -> sync.afterCommit());
        verify(producer).publishEvent(argThat(event -> event.status().equals("CREATED")
                && event.trackingNumber().equals(response.trackingNumber())));
    }

    @Test
    void missingShipmentReturnsDomainException() {
        when(repo.findByTrackingNumber("missing")).thenReturn(Optional.empty());
        assertThrows(ShipmentNotFoundException.class, () -> service.getShipmentByTrackingNumber("missing"));
    }

    @Test
    void invalidTransitionDoesNotSaveOrPublish() {
        Shipment shipment = new Shipment();
        shipment.setStatus(ShipmentStatus.CREATED);
        when(repo.findByTrackingNumber("LOC-TEST")).thenReturn(Optional.of(shipment));
        assertThrows(InvalidShipmentStatusException.class,
                () -> service.updateShipmentStatus("LOC-TEST", new UpdateShipmentStatusRequest(ShipmentStatus.DELIVERED)));
        verify(repo, never()).saveAndFlush(any());
        verifyNoInteractions(producer);
    }

    @Test
    void validTransitionSavesAndSchedulesEvent() {
        TransactionSynchronizationManager.initSynchronization();
        Shipment shipment = new Shipment();
        shipment.setTrackingNumber("LOC-TEST");
        shipment.setStatus(ShipmentStatus.CREATED);
        when(repo.findByTrackingNumber("LOC-TEST")).thenReturn(Optional.of(shipment));
        when(repo.saveAndFlush(shipment)).thenReturn(shipment);
        assertEquals(ShipmentStatus.PICKED_UP,
                service.updateShipmentStatus("LOC-TEST", new UpdateShipmentStatusRequest(ShipmentStatus.PICKED_UP)).status());
        verify(repo).saveAndFlush(shipment);
        TransactionSynchronizationManager.getSynchronizations().forEach(sync -> sync.afterCommit());
        verify(producer).publishEvent(argThat(event -> event.status().equals("PICKED_UP")));
    }

    @Test
    void lifecycleAllowsOnlyDefinedEdges() {
        for (ShipmentStatus from : ShipmentStatus.values()) {
            for (ShipmentStatus to : ShipmentStatus.values()) {
                boolean allowed = switch (from) {
                    case CREATED -> to == ShipmentStatus.PICKED_UP || to == ShipmentStatus.CANCELLED;
                    case PICKED_UP -> to == ShipmentStatus.IN_TRANSIT;
                    case IN_TRANSIT -> to == ShipmentStatus.OUT_FOR_DELIVERY;
                    case OUT_FOR_DELIVERY -> to == ShipmentStatus.DELIVERED;
                    case DELIVERED, CANCELLED -> false;
                };
                assertEquals(allowed, from.canTransitionTo(to), from + " -> " + to);
            }
        }
    }
}
