package helloworld;

import helloworld.domain.LocationServiceImpl;
import helloworld.infrastructure.resilience.ResilienceConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(MockitoExtension.class)
public class ResiliencePatternsIntegrationTest {

    private ResilienceConfig resilienceConfig;
    private AtomicInteger callCount;

    @BeforeEach
    void setUp() {
        resilienceConfig = new ResilienceConfig();
        callCount = new AtomicInteger(0);
    }

    @Test
    void shouldHandleRateLimiting() {
        // Given
        LocationServiceImpl locationService = new LocationServiceImpl();
        int requestCount = 150; // More than our rate limit of 100 per second

        // When
        long startTime = System.currentTimeMillis();
        CompletableFuture<?>[] futures = IntStream.range(0, requestCount)
            .mapToObj(i -> CompletableFuture.runAsync(() -> {
                try {
                    locationService.getCurrentLocation();
                } catch (IOException e) {
                    // Expected for some calls due to rate limiting
                }
            }))
            .toArray(CompletableFuture[]::new);

        // Then
        CompletableFuture.allOf(futures).join();
        long duration = System.currentTimeMillis() - startTime;
        assertThat(duration).isGreaterThanOrEqualTo(TimeUnit.SECONDS.toMillis(1));
    }

    @Test
    void shouldHandleCircuitBreaker() throws IOException {
        // Given
        LocationServiceImpl locationService = new LocationServiceImpl();
        CircuitBreaker circuitBreaker = CircuitBreaker.ofDefaults("test");

        // When/Then
        // First call should succeed
        String location = locationService.getCurrentLocation();
        assertThat(location).isEqualTo("us-west-2");

        // Force circuit breaker to open
        IntStream.range(0, 10).forEach(i -> {
            try {
                locationService.getCurrentLocation();
            } catch (Exception e) {
                // Expected
            }
        });

        // Verify circuit breaker behavior
        assertThatThrownBy(() -> locationService.getCurrentLocation())
            .isInstanceOf(IOException.class)
            .hasMessageContaining("Failed to get location");
    }

    @Test
    void shouldHandleRetry() {
        // Given
        LocationServiceImpl locationService = new LocationServiceImpl();

        // When/Then
        assertThatThrownBy(() -> {
            locationService.getCurrentLocation();
        })
            .isInstanceOf(IOException.class)
            .hasMessageContaining("Failed to get location");
    }

    @Test
    void shouldRetryFailedOperation() {
        // Given
        AtomicInteger attempts = new AtomicInteger(0);

        // When/Then
        String result = resilienceConfig.executeWithResilience(v -> {
            if (attempts.incrementAndGet() < 3) {
                throw new RuntimeException("Temporary failure");
            }
            return "Success after retry";
        });

        assertThat(result).isEqualTo("Success after retry");
        assertThat(attempts.get()).isEqualTo(3);
    }

    @Test
    void shouldOpenCircuitAfterFailures() {
        // Given
        int failureCount = 0;

        // When/Then
        for (int i = 0; i < 10; i++) {
            try {
                resilienceConfig.executeWithResilience(v -> {
                    throw new RuntimeException("Simulated failure");
                });
            } catch (Exception e) {
                failureCount++;
            }
        }

        // Circuit should be open now
        assertThatThrownBy(() -> 
            resilienceConfig.executeWithResilience(v -> "Success")
        ).isInstanceOf(CallNotPermittedException.class);
    }

    @Test
    void shouldSucceedWithoutRetryWhenOperationSuccessful() {
        // Given/When
        String result = resilienceConfig.executeWithResilience(v -> "Immediate success");

        // Then
        assertThat(result).isEqualTo("Immediate success");
        assertThat(callCount.get()).isZero();
    }

    @Test
    void shouldNotRetryOnSecurityException() {
        // Given
        AtomicInteger attempts = new AtomicInteger(0);
        
        // When/Then
        assertThatThrownBy(() ->
            ResilienceConfig.executeWithResilience(
                "secureOperation",
                () -> {
                    attempts.incrementAndGet();
                    throw new SecurityException("Access denied");
                }
            )
        ).isInstanceOf(SecurityException.class);
        
        assertThat(attempts.get()).isEqualTo(1);
    }
}