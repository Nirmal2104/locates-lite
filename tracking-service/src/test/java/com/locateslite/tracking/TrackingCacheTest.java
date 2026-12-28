package com.locateslite.tracking;

import com.locateslite.tracking.cache.TrackingCache;
import com.locateslite.tracking.dto.TrackingEventResponse;
import com.locateslite.tracking.enums.ShipmentStatus;
import java.time.Duration;
import java.util.List;
import java.util.function.Supplier;
import org.junit.jupiter.api.*;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import tools.jackson.databind.json.JsonMapper;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TrackingCacheTest {
    private final StringRedisTemplate redis = mock(StringRedisTemplate.class);
    @SuppressWarnings("unchecked")
    private final ValueOperations<String, String> values = mock(ValueOperations.class);
    private final JsonMapper mapper = JsonMapper.builder().build();
    private final TrackingCache cache = new TrackingCache(redis, mapper, 120);
    private final TrackingEventResponse response = new TrackingEventResponse(1L, "LOC-TEST",
            ShipmentStatus.CREATED, "Pune", "Created", null, null);

    @BeforeEach void setup() { when(redis.opsForValue()).thenReturn(values); }
    @AfterEach void clear() {
        if (TransactionSynchronizationManager.isSynchronizationActive()) TransactionSynchronizationManager.clearSynchronization();
    }

    @Test void missLoadsAndStoresWithTtl() {
        assertEquals(response, cache.latest("LOC-TEST", () -> response));
        verify(values).set("locates:tracking:latest:LOC-TEST", mapper.writeValueAsString(response), Duration.ofSeconds(120));
    }

    @Test void hitAvoidsDatabase() {
        when(values.get("locates:tracking:latest:LOC-TEST")).thenReturn(mapper.writeValueAsString(response));
        assertEquals(response, cache.latest("LOC-TEST", () -> { throw new AssertionError("Unexpected DB load"); }));
    }

    @Test void redisFailureFallsBack() {
        when(values.get(anyString())).thenThrow(new IllegalStateException("offline"));
        assertEquals(response, cache.latest("LOC-TEST", () -> response));
    }

    @Test void bothKeysEvictedOnlyAfterCommit() {
        TransactionSynchronizationManager.initSynchronization();
        cache.invalidateAfterCommit("LOC-TEST");
        verify(redis, never()).delete(anyCollection());
        TransactionSynchronizationManager.getSynchronizations().forEach(sync -> sync.afterCommit());
        verify(redis).delete(List.of("locates:tracking:history:LOC-TEST", "locates:tracking:latest:LOC-TEST"));
    }
}
