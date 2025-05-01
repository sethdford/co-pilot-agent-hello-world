package helloworld.infrastructure.resilience;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.core.IntervalFunction;

import javax.inject.Singleton;
import java.time.Duration;

@Singleton
public class ResilienceConfig {
    private final CircuitBreaker circuitBreaker;
    private final Retry retry;

    public ResilienceConfig() {
        this.circuitBreaker = createCircuitBreaker();
        this.retry = createRetry();
    }

    private CircuitBreaker createCircuitBreaker() {
        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
            .failureRateThreshold(50)
            .slidingWindowSize(10)
            .minimumNumberOfCalls(5)
            .waitDurationInOpenState(Duration.ofSeconds(10))
            .permittedNumberOfCallsInHalfOpenState(3)
            .build();

        return CircuitBreaker.of("lambda-circuit-breaker", config);
    }

    private Retry createRetry() {
        RetryConfig config = RetryConfig.custom()
            .maxAttempts(3)
            .waitDuration(Duration.ofMillis(100))
            .intervalFunction(IntervalFunction.ofExponentialBackoff(100, 2.0))
            .build();

        return Retry.of("lambda-retry", config);
    }

    public CircuitBreaker getCircuitBreaker() {
        return circuitBreaker;
    }

    public Retry getRetry() {
        return retry;
    }

    public <T> T executeWithResilience(ResilienceOperation<T> operation) {
        return Retry.decorateFunction(retry, 
            CircuitBreaker.decorateFunction(circuitBreaker, operation::execute)
        ).apply(null);
    }

    @FunctionalInterface
    public interface ResilienceOperation<T> {
        T execute(Void input) throws Exception;
    }
}