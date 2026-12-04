package com.locateslite.shipment.dto;

import com.locateslite.shipment.enums.ShipmentStatus;
import java.time.LocalDateTime;

public record ShipmentResponse(

    Long id,
    String trackingNumber,
    String senderName,
    String receiverName,
    String origin,
    String destination,
    ShipmentStatus status,
    LocalDateTime createdAt,
    LocalDateTime updatedAt

) {
}