
package com.locateslite.tracking.controller;

import com.locateslite.tracking.dto.CreateTrackingEventRequest;
import com.locateslite.tracking.dto.TrackingEventResponse;
import com.locateslite.tracking.service.TrackingEventService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tracking")
public class TrackingEventController {

    private final TrackingEventService trackingEventService;

    public TrackingEventController(
            TrackingEventService trackingEventService) {
        this.trackingEventService = trackingEventService;
    }

    @PostMapping("/events")
    public ResponseEntity<TrackingEventResponse> createTrackingEvent(
            @Valid @RequestBody CreateTrackingEventRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(trackingEventService.createTrackingEvent(request));
    }

    @GetMapping("/{trackingNumber}/history")
    public ResponseEntity<List<TrackingEventResponse>> getTrackingHistory(
            @PathVariable("trackingNumber") String trackingNumber) {

        return ResponseEntity.ok(
                trackingEventService.getTrackingHistory(trackingNumber));
    }

    @GetMapping("/{trackingNumber}/latest")
    public ResponseEntity<TrackingEventResponse> getLatestTrackingEvent(
            @PathVariable("trackingNumber") String trackingNumber) {

        return ResponseEntity.ok(
                trackingEventService.getLatestTrackingEvent(trackingNumber));
    }
}
