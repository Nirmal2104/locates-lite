package com.locateslite.shipment.dto;

import com.locateslite.shipment.enums.ShipmentStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateShipmentStatusRequest(

    @NotNull(message = "Shipment status is required")
    ShipmentStatus status

) {
}