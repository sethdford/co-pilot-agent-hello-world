package helloworld.infrastructure.resilience;

import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.core.IntervalFunction;
import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;

public class RetryConfig {
    private static final ConcurrentHashMap<String, Retry> retries = new ConcurrentHashMap<>();
    
    public static Retry getRetry(String name) {
        return retries.computeIfAbsent(name, key -> createRetry(key));
    }
    
    private static Retry createRetry(String name) {
        io.github.resilience4j.retry.RetryConfig config = io.github.resilience4j.retry.RetryConfig.custom()
            .maxAttempts(3)
            .waitDuration(Duration.ofMillis(100))
            .intervalFunction(IntervalFunction.ofExponentialBackoff(100, 2.0))
            .retryExceptions(Exception.class)
            .build();
            
        return Retry.of(name, config);
    }
}