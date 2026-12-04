package com.locateslite.shipment.enums;

public enum ShipmentStatus {

    CREATED,
    PICKED_UP,
    IN_TRANSIT,
    OUT_FOR_DELIVERY,
    DELIVERED,
    CANCELLED;

    public boolean canTransitionTo(ShipmentStatus nextStatus) {

        if (nextStatus == null) {
            return false;
        }

        return switch (this) {

            case CREATED ->
                    nextStatus == PICKED_UP ||
                    nextStatus == CANCELLED;

            case PICKED_UP ->
                    nextStatus == IN_TRANSIT;

            case IN_TRANSIT ->
                    nextStatus == OUT_FOR_DELIVERY;

            case OUT_FOR_DELIVERY ->
                    nextStatus == DELIVERED;

            case DELIVERED, CANCELLED -> false;
        };
    }
}