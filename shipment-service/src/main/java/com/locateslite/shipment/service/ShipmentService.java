package com.locateslite.shipment.service;

import com.locateslite.shipment.dto.CreateShipmentRequest;
import com.locateslite.shipment.dto.ShipmentResponse;
import com.locateslite.shipment.dto.UpdateShipmentStatusRequest;
import com.locateslite.shipment.entity.Shipment;
import com.locateslite.shipment.enums.ShipmentStatus;
import com.locateslite.shipment.event.ShipmentEvent;
import com.locateslite.shipment.exception.ShipmentNotFoundException;
import com.locateslite.shipment.exception.InvalidShipmentStatusException;
import com.locateslite.shipment.producer.ShipmentEventProducer;
import com.locateslite.shipment.repository.ShipmentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class ShipmentService {

    private final ShipmentRepository shipmentRepository;
    private final ShipmentEventProducer shipmentEventProducer;

    public ShipmentService(
            ShipmentRepository shipmentRepository,
            ShipmentEventProducer shipmentEventProducer) {

        this.shipmentRepository = shipmentRepository;
        this.shipmentEventProducer = shipmentEventProducer;
    }

    @Transactional
    public ShipmentResponse createShipment(CreateShipmentRequest request) {

        Shipment shipment = new Shipment();

        shipment.setTrackingNumber(generateTrackingNumber());
        shipment.setSenderName(request.senderName());
        shipment.setReceiverName(request.receiverName());
        shipment.setOrigin(request.origin());
        shipment.setDestination(request.destination());
        shipment.setStatus(ShipmentStatus.CREATED);

        Shipment savedShipment = shipmentRepository.save(shipment);

        // Publish shipment creation event after database commit
        publishShipmentEvent(
                savedShipment,
                savedShipment.getOrigin(),
                "Shipment created successfully"
        );

        return mapToResponse(savedShipment);
    }

    @Transactional(readOnly = true)
    public List<ShipmentResponse> getAllShipments() {

        return shipmentRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ShipmentResponse getShipmentByTrackingNumber(
            String trackingNumber) {

        Shipment shipment = shipmentRepository
                .findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new ShipmentNotFoundException(
                        "Shipment not found: " + trackingNumber));

        return mapToResponse(shipment);
    }

    @Transactional
    public ShipmentResponse updateShipmentStatus(
            String trackingNumber,
            UpdateShipmentStatusRequest request) {

        Shipment shipment = shipmentRepository
                .findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new ShipmentNotFoundException(
                        "Shipment not found: " + trackingNumber));

        ShipmentStatus currentStatus = shipment.getStatus();
        ShipmentStatus nextStatus = request.status();

        // Validate shipment lifecycle transition
        if (!currentStatus.canTransitionTo(nextStatus)) {
            throw new InvalidShipmentStatusException(
                    "Invalid status transition from "
                            + currentStatus + " to " + nextStatus);
        }

        shipment.setStatus(nextStatus);

        Shipment updatedShipment =
                shipmentRepository.saveAndFlush(shipment);

        // Publish shipment status update event
        publishShipmentEvent(
                updatedShipment,
                resolveEventLocation(updatedShipment),
                "Shipment status updated from "
                        + currentStatus + " to " + nextStatus
        );

        return mapToResponse(updatedShipment);
    }

    // Create and publish Kafka event after successful database commit
    private void publishShipmentEvent(
            Shipment shipment,
            String location,
            String description) {

        ShipmentEvent event = new ShipmentEvent(
                UUID.randomUUID().toString(),
                shipment.getTrackingNumber(),
                shipment.getStatus().name(),
                location,
                description,
                Instant.now()
        );

        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {

                    @Override
                    public void afterCommit() {
                        try {
                            shipmentEventProducer.publishEvent(event);
                        } catch (RuntimeException ex) {
                            org.slf4j.LoggerFactory.getLogger(ShipmentService.class)
                                    .error("Shipment committed but Kafka publish failed: {}", event.eventId(), ex);
                        }
                    }
                }
        );
    }

    // Resolve event location using available shipment information
    private String resolveEventLocation(Shipment shipment) {

        return switch (shipment.getStatus()) {

            case CREATED, PICKED_UP, CANCELLED ->
                    shipment.getOrigin();

            case IN_TRANSIT, OUT_FOR_DELIVERY ->
                    "Unknown";

            case DELIVERED ->
                    shipment.getDestination();
        };
    }

    private String generateTrackingNumber() {

        String trackingNumber;

        do {
            trackingNumber = "LOC-" + UUID.randomUUID()
                    .toString()
                    .replace("-", "")
                    .substring(0, 12)
                    .toUpperCase();

        } while (shipmentRepository
                .existsByTrackingNumber(trackingNumber));

        return trackingNumber;
    }

    private ShipmentResponse mapToResponse(Shipment shipment) {

        return new ShipmentResponse(
                shipment.getId(),
                shipment.getTrackingNumber(),
                shipment.getSenderName(),
                shipment.getReceiverName(),
                shipment.getOrigin(),
                shipment.getDestination(),
                shipment.getStatus(),
                shipment.getCreatedAt(),
                shipment.getUpdatedAt()
        );
    }
}
