
package com.locateslite.tracking.repository;

import com.locateslite.tracking.entity.TrackingEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TrackingEventRepository
        extends JpaRepository<TrackingEvent, Long> {

    boolean existsByEventId(String eventId);

    List<TrackingEvent>
        findByTrackingNumberOrderByEventTimeAscIdAsc(
            String trackingNumber
        );

    Optional<TrackingEvent>
        findFirstByTrackingNumberOrderByEventTimeDescIdDesc(
            String trackingNumber
        );
}
