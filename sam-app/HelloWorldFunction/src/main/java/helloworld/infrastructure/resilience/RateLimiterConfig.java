package helloworld.infrastructure.resilience;

import io.github.resilience4j.ratelimiter.RateLimiter;

import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;

public class RateLimiterConfig {
    private static final ConcurrentHashMap<String, RateLimiter> rateLimiters = new ConcurrentHashMap<>();
    
    public static RateLimiter getRateLimiter(String name) {
        return rateLimiters.computeIfAbsent(name, key -> createRateLimiter(key));
    }
    
    private static RateLimiter createRateLimiter(String name) {
        io.github.resilience4j.ratelimiter.RateLimiterConfig config = io.github.resilience4j.ratelimiter.RateLimiterConfig.custom()
            .limitRefreshPeriod(Duration.ofSeconds(1))
            .limitForPeriod(100)
            .timeoutDuration(Duration.ofMillis(25))
            .build();
            
        return RateLimiter.of(name, config);
    }
}