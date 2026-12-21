package com.locateslite.tracking.dto;

import com.locateslite.tracking.enums.ShipmentStatus;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateTrackingEventRequest(

        @NotBlank(message = "Tracking number is required")
        @Size(max = 50)
        String trackingNumber,

        @NotNull(message = "Shipment status is required")
        ShipmentStatus status,

        @Size(max = 150)
        String location,

        @Size(max = 500)
        String description

) {
}