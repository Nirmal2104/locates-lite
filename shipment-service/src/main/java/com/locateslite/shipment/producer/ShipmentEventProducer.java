package com.locateslite.shipment.producer;

import com.locateslite.shipment.event.ShipmentEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class ShipmentEventProducer {

    private static final Logger log =
            LoggerFactory.getLogger(ShipmentEventProducer.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper jsonMapper;

    @Value("${app.kafka.topic.shipment-events}")
    private String topic;

    public ShipmentEventProducer(
            KafkaTemplate<String, String> kafkaTemplate,
            JsonMapper jsonMapper) {

        this.kafkaTemplate = kafkaTemplate;
        this.jsonMapper = jsonMapper;
    }

    public void publishEvent(ShipmentEvent event) {

        String message = jsonMapper.writeValueAsString(event);

        kafkaTemplate.send(
                topic,
                event.trackingNumber(),
                message
        ).whenComplete((result, exception) -> {

            if (exception != null) {
                log.error(
                        "Failed to publish shipment event: {}",
                        event.trackingNumber(),
                        exception
                );
            } else {
                log.info(
                        "Shipment event published: trackingNumber={}, status={}, partition={}, offset={}",
                        event.trackingNumber(),
                        event.status(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset()
                );
            }
        });
    }
}