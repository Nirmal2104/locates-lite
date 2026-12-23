
package com.locateslite.tracking.consumer;

import com.locateslite.tracking.event.ShipmentEvent;
import com.locateslite.tracking.service.TrackingEventService;

import tools.jackson.databind.ObjectMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class ShipmentEventConsumer {

    private static final Logger log =
            LoggerFactory.getLogger(ShipmentEventConsumer.class);

    private final ObjectMapper objectMapper;
    private final TrackingEventService trackingEventService;

    public ShipmentEventConsumer(
            ObjectMapper objectMapper,
            TrackingEventService trackingEventService) {

        this.objectMapper = objectMapper;
        this.trackingEventService = trackingEventService;
    }

    @KafkaListener(topics = "${app.kafka.topic.shipment-events}")
    public void consumeShipmentEvent(String message) {

        log.info("Shipment event received from Kafka");

        ShipmentEvent shipmentEvent =
                objectMapper.readValue(message, ShipmentEvent.class);

        trackingEventService.processShipmentEvent(shipmentEvent);
    }
}
