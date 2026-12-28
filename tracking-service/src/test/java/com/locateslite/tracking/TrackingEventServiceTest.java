package com.locateslite.tracking;

import com.locateslite.tracking.cache.TrackingCache;
import com.locateslite.tracking.dto.*;
import com.locateslite.tracking.entity.TrackingEvent;
import com.locateslite.tracking.enums.ShipmentStatus;
import com.locateslite.tracking.event.ShipmentEvent;
import com.locateslite.tracking.exception.TrackingEventNotFoundException;
import com.locateslite.tracking.repository.TrackingEventRepository;
import com.locateslite.tracking.service.TrackingEventService;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class TrackingEventServiceTest {
    private final TrackingEventRepository repo = mock(TrackingEventRepository.class);
    private final TrackingCache cache = mock(TrackingCache.class);
    private final TrackingEventService service = new TrackingEventService(repo, cache);

    @Test
    void incomingEventPersistsAndInvalidates() {
        var event = new ShipmentEvent("event-1", "LOC-TEST", "CREATED", "Pune", "Created", Instant.now());
        service.processShipmentEvent(event);
        verify(repo).saveAndFlush(argThat(e -> "event-1".equals(e.getEventId())
                && e.getStatus() == ShipmentStatus.CREATED));
        verify(cache).invalidateAfterCommit("LOC-TEST");
    }

    @Test
    void duplicateEventIgnored() {
        when(repo.existsByEventId("event-1")).thenReturn(true);
        service.processShipmentEvent(new ShipmentEvent("event-1", "LOC-TEST", "CREATED", "Pune", null, Instant.now()));
        verify(repo, never()).saveAndFlush(any());
        verifyNoInteractions(cache);
    }

    @Test
    void missingHistoryRaisesNotFound() {
        when(cache.history(eq("missing"), any())).thenAnswer(i -> ((Supplier<?>) i.getArgument(1)).get());
        when(repo.findByTrackingNumberOrderByEventTimeAscIdAsc("missing")).thenReturn(List.of());
        assertThrows(TrackingEventNotFoundException.class, () -> service.getTrackingHistory("missing"));
    }

    @Test
    void latestMapsDatabaseResult() {
        TrackingEvent e = new TrackingEvent();
        e.setTrackingNumber("LOC-TEST");
        e.setStatus(ShipmentStatus.IN_TRANSIT);
        when(cache.latest(eq("LOC-TEST"), any())).thenAnswer(i -> ((Supplier<?>) i.getArgument(1)).get());
        when(repo.findFirstByTrackingNumberOrderByEventTimeDescIdDesc("LOC-TEST")).thenReturn(Optional.of(e));
        assertEquals(ShipmentStatus.IN_TRANSIT, service.getLatestTrackingEvent("LOC-TEST").status());
    }

    @Test
    void manualEventInvalidatesCache() {
        when(repo.save(any())).thenAnswer(i -> i.getArgument(0));
        var dto = new CreateTrackingEventRequest("LOC-TEST", ShipmentStatus.CREATED, "Pune", null);
        assertEquals("LOC-TEST", service.createTrackingEvent(dto).trackingNumber());
        verify(cache).invalidateAfterCommit("LOC-TEST");
    }
}
