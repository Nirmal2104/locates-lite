package com.locateslite.shipment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateShipmentRequest(

    @NotBlank(message = "Sender name is required")
    @Size(max = 100)
    String senderName,

    @NotBlank(message = "Receiver name is required")
    @Size(max = 100)
    String receiverName,

    @NotBlank(message = "Origin is required")
    @Size(max = 150)
    String origin,

    @NotBlank(message = "Destination is required")
    @Size(max = 150)
    String destination

) {
}