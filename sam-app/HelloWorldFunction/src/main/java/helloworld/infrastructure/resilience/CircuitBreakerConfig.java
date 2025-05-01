package helloworld.infrastructure.resilience;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;

public class CircuitBreakerConfig {
    private static final ConcurrentHashMap<String, CircuitBreaker> circuitBreakers = new ConcurrentHashMap<>();
    
    public static CircuitBreaker getCircuitBreaker(String name) {
        return circuitBreakers.computeIfAbsent(name, key -> createCircuitBreaker(key));
    }
    
    private static CircuitBreaker createCircuitBreaker(String name) {
        io.github.resilience4j.circuitbreaker.CircuitBreakerConfig config = 
            io.github.resilience4j.circuitbreaker.CircuitBreakerConfig.custom()
                .failureRateThreshold(50)
                .waitDurationInOpenState(Duration.ofSeconds(10))
                .permittedNumberOfCallsInHalfOpenState(5)
                .slidingWindowSize(10)
                .minimumNumberOfCalls(5)
                .build();
            
        return CircuitBreaker.of(name, config);
    }
}