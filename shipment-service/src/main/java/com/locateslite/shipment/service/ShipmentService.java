package com.locateslite.shipment.service;

import com.locateslite.shipment.dto.CreateShipmentRequest;
import com.locateslite.shipment.dto.ShipmentResponse;
import com.locateslite.shipment.dto.UpdateShipmentStatusRequest;
import com.locateslite.shipment.entity.Shipment;
import com.locateslite.shipment.enums.ShipmentStatus;
import com.locateslite.shipment.exception.ShipmentNotFoundException;
import com.locateslite.shipment.exception.InvalidShipmentStatusException;
import com.locateslite.shipment.repository.ShipmentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ShipmentService {

    private final ShipmentRepository shipmentRepository;

    public ShipmentService(ShipmentRepository shipmentRepository) {
        this.shipmentRepository = shipmentRepository;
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

        // NEW: Get current and requested shipment status
        ShipmentStatus currentStatus = shipment.getStatus();
        ShipmentStatus nextStatus = request.status();

        // NEW: Validate shipment status transition
        if (!currentStatus.canTransitionTo(nextStatus)) {
            throw new InvalidShipmentStatusException(
                    "Invalid status transition from "
                            + currentStatus + " to " + nextStatus);
        }

        shipment.setStatus(nextStatus);

        Shipment updatedShipment =
                shipmentRepository.saveAndFlush(shipment);

        return mapToResponse(updatedShipment);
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