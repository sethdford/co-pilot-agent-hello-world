package helloworld.domain;

import helloworld.infrastructure.resilience.CircuitBreakerConfig;
import helloworld.infrastructure.resilience.RetryConfig;
import helloworld.infrastructure.resilience.RateLimiterConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.ratelimiter.RateLimiter;
import lombok.extern.log4j.Log4j2;
import software.amazon.lambda.powertools.metrics.Metrics;
import javax.inject.Inject;
import javax.inject.Singleton;
import java.io.IOException;
import java.util.Optional;
import java.util.function.Supplier;

@Log4j2
@Singleton
public class LocationServiceImpl implements LocationService {
    private final CircuitBreaker circuitBreaker;
    private final Retry retry;
    private final RateLimiter rateLimiter;

    @Inject
    public LocationServiceImpl() {
        this.circuitBreaker = CircuitBreakerConfig.getCircuitBreaker("locationService");
        this.retry = RetryConfig.getRetry("locationService");
        this.rateLimiter = RateLimiterConfig.getRateLimiter("locationService");
    }

    @Override
    @Metrics(namespace = "LocationService")
    public Optional<String> getCurrentLocation() throws IOException {
        Supplier<Optional<String>> decoratedSupplier = CircuitBreaker.decorateSupplier(
            circuitBreaker,
            Retry.decorateSupplier(
                retry,
                RateLimiter.decorateSupplier(
                    rateLimiter,
                    this::fetchLocationOptional
                )
            )
        );
        try {
            return decoratedSupplier.get();
        } catch (Exception e) {
            log.error("Failed to get location after retries", e);
            throw new IOException("Failed to get location", e);
        }
    }

    private Optional<String> fetchLocationOptional() {
        try {
            Thread.sleep(50);
            return Optional.of("us-west-2");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return Optional.empty();
        }
    }
}