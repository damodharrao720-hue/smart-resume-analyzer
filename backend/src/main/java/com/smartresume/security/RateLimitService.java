package com.smartresume.security;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Bucket4j;
import io.github.bucket4j.Refill;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitService {

    private final Map<String, Bucket> cache = new ConcurrentHashMap<>();

    // 100 requests per minute per user
    private final Bandwidth limit = Bandwidth.classic(100, Refill.intervally(100, Duration.ofMinutes(1)));

    public boolean allowRequest(String userId) {
        Bucket bucket = cache.computeIfAbsent(userId, k -> Bucket4j.builder()
                .addLimit(limit)
                .build());
        return bucket.tryConsume(1);
    }

    public long getAvailableTokens(String userId) {
        Bucket bucket = cache.get(userId);
        return bucket != null ? bucket.getAvailableTokens() : 100;
    }
}
