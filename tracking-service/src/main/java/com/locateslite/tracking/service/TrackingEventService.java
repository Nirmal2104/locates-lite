
package com.locateslite.tracking.service;

import com.locateslite.tracking.dto.CreateTrackingEventRequest;
import com.locateslite.tracking.dto.TrackingEventResponse;
import com.locateslite.tracking.entity.TrackingEvent;
import com.locateslite.tracking.exception.TrackingEventNotFoundException;
import com.locateslite.tracking.repository.TrackingEventRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class TrackingEventService {

    private final TrackingEventRepository trackingEventRepository;

    public TrackingEventService(
            TrackingEventRepository trackingEventRepository) {
        this.trackingEventRepository = trackingEventRepository;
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

        return mapToResponse(savedEvent);
    }

    @Transactional(readOnly = true)
    public List<TrackingEventResponse> getTrackingHistory(
            String trackingNumber) {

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
