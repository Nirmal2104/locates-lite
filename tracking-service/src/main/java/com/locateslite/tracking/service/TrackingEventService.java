
package com.locateslite.tracking.service;

import com.locateslite.tracking.cache.TrackingCache;
import com.locateslite.tracking.dto.CreateTrackingEventRequest;
import com.locateslite.tracking.dto.TrackingEventResponse;
import com.locateslite.tracking.entity.TrackingEvent;
import com.locateslite.tracking.enums.ShipmentStatus;
import com.locateslite.tracking.event.ShipmentEvent;
import com.locateslite.tracking.exception.TrackingEventNotFoundException;
import com.locateslite.tracking.repository.TrackingEventRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
@Transactional
public class TrackingEventService {

    private static final Logger log =
            LoggerFactory.getLogger(TrackingEventService.class);

    private final TrackingEventRepository trackingEventRepository;
    private final TrackingCache cache;

    public TrackingEventService(
            TrackingEventRepository trackingEventRepository, TrackingCache cache) {
        this.trackingEventRepository = trackingEventRepository;
        this.cache = cache;
    }

    public TrackingEventResponse createTrackingEvent(
            CreateTrackingEventRequest request) {

        TrackingEvent event = new TrackingEvent();

        event.setTrackingNumber(request.trackingNumber());
        event.setStatus(request.status());
        event.setLocation(request.location());
        event.setDescription(request.description());
        event.setEventTime(LocalDateTime.now());

        TrackingEvent savedEvent =
                trackingEventRepository.save(event);

        cache.invalidateAfterCommit(savedEvent.getTrackingNumber());
        return mapToResponse(savedEvent);
    }

    public void processShipmentEvent(ShipmentEvent shipmentEvent) {

        if (shipmentEvent.eventId() == null
                || shipmentEvent.eventId().isBlank()) {
            throw new IllegalArgumentException(
                    "Shipment event ID is required");
        }

        if (trackingEventRepository.existsByEventId(
                shipmentEvent.eventId())) {

            log.warn("Duplicate shipment event ignored: {}",
                    shipmentEvent.eventId());

            return;
        }

        TrackingEvent event = new TrackingEvent();

        event.setEventId(shipmentEvent.eventId());
        event.setTrackingNumber(shipmentEvent.trackingNumber());
        event.setStatus(
                ShipmentStatus.valueOf(shipmentEvent.status()));
        event.setLocation(shipmentEvent.location());
        event.setDescription(shipmentEvent.description());

        if (shipmentEvent.eventTime() != null) {
            event.setEventTime(
                    LocalDateTime.ofInstant(
                            shipmentEvent.eventTime(),
                            ZoneId.systemDefault()));
        } else {
            event.setEventTime(LocalDateTime.now());
        }

        trackingEventRepository.saveAndFlush(event);
        cache.invalidateAfterCommit(event.getTrackingNumber());

        log.info("Tracking event processed: {} | Status: {}",
                shipmentEvent.trackingNumber(),
                shipmentEvent.status());
    }

    @Transactional(readOnly = true)
    public List<TrackingEventResponse> getTrackingHistory(
            String trackingNumber) {
        return cache.history(trackingNumber, () -> loadHistory(trackingNumber));
    }

    private List<TrackingEventResponse> loadHistory(String trackingNumber) {
        List<TrackingEvent> events = trackingEventRepository
                .findByTrackingNumberOrderByEventTimeAscIdAsc(
                        trackingNumber);

        if (events.isEmpty()) {
            throw new TrackingEventNotFoundException(
                    "Tracking history not found for: " + trackingNumber);
        }

        return events.stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TrackingEventResponse getLatestTrackingEvent(
            String trackingNumber) {
        return cache.latest(trackingNumber, () -> loadLatest(trackingNumber));
    }

    private TrackingEventResponse loadLatest(String trackingNumber) {
        TrackingEvent event = trackingEventRepository
                .findFirstByTrackingNumberOrderByEventTimeDescIdDesc(
                        trackingNumber)
                .orElseThrow(() ->
                        new TrackingEventNotFoundException(
                                "Tracking event not found for: "
                                        + trackingNumber));

        return mapToResponse(event);
    }

    private TrackingEventResponse mapToResponse(
            TrackingEvent event) {

        return new TrackingEventResponse(
                event.getId(),
                event.getTrackingNumber(),
                event.getStatus(),
                event.getLocation(),
                event.getDescription(),
                event.getEventTime(),
                event.getCreatedAt()
        );
    }
}

