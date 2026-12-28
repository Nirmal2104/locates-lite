package com.locateslite.tracking.cache;

import com.locateslite.tracking.dto.TrackingEventResponse;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import tools.jackson.databind.ObjectMapper;

/** Cache-aside: MySQL remains authoritative; Redis failure is non-fatal. */
@Component
public class TrackingCache {
    private static final Logger log = LoggerFactory.getLogger(TrackingCache.class);
    private final StringRedisTemplate redis;
    private final ObjectMapper mapper;
    private final Duration ttl;

    public TrackingCache(StringRedisTemplate redis, ObjectMapper mapper,
                         @Value("${app.cache.ttl-seconds:120}") long seconds) {
        this.redis = redis;
        this.mapper = mapper;
        this.ttl = Duration.ofSeconds(seconds);
    }

    public List<TrackingEventResponse> history(String number, Supplier<List<TrackingEventResponse>> load) {
        return Arrays.asList(get("history", number, TrackingEventResponse[].class,
                () -> load.get().toArray(TrackingEventResponse[]::new)));
    }

    public TrackingEventResponse latest(String number, Supplier<TrackingEventResponse> load) {
        return get("latest", number, TrackingEventResponse.class, load);
    }

    private <T> T get(String type, String number, Class<T> valueType, Supplier<T> load) {
        String key = key(type, number);
        try {
            String json = redis.opsForValue().get(key);
            if (json != null) {
                T value = mapper.readValue(json, valueType);
                if (value != null) return value;
            }
        } catch (RuntimeException e) {
            log.warn("Redis read unavailable; falling back to MySQL");
        }
        T value = load.get();
        try {
            redis.opsForValue().set(key, mapper.writeValueAsString(value), ttl);
        } catch (RuntimeException e) {
            log.warn("Redis write unavailable");
        }
        return value;
    }

    public void invalidateAfterCommit(String number) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override public void afterCommit() {
                try {
                    redis.delete(List.of(key("history", number), key("latest", number)));
                } catch (RuntimeException e) {
                    log.warn("Redis invalidation unavailable; cached entries will expire");
                }
            }
        });
    }

    private String key(String type, String number) {
        return "locates:tracking:" + type + ":" + number;
    }
}
