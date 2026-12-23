package com.locateslite.tracking.event;

import java.time.Instant;

public record ShipmentEvent(
        String eventId,
        String trackingNumber,
        String status,
        String location,
        String description,
        Instant eventTime
) {
}