package com.locateslite.tracking.dto;

import com.locateslite.tracking.enums.ShipmentStatus;

import java.time.LocalDateTime;

public record TrackingEventResponse(

        Long id,
        String trackingNumber,
        ShipmentStatus status,
        String location,
        String description,
        LocalDateTime eventTime,
        LocalDateTime createdAt

) {
}