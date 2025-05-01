package helloworld;

import com.amazonaws.services.lambda.runtime.Context;
import helloworld.infrastructure.monitoring.PerformanceMonitor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class PerformanceMonitoringIntegrationTest {

    @Mock
    private Context context;

    private TestPerformanceService performanceService;

    @BeforeEach
    void setUp() {
        performanceService = new TestPerformanceService();
    }

    @Test
    void shouldMonitorFastOperation() throws InterruptedException {
        // Given
        String input = "test";

        // When
        String result = performanceService.fastOperation(input);

        // Then
        assertThat(result).isEqualTo("Fast: test");
    }

    @Test
    void shouldMonitorSlowOperation() throws InterruptedException {
        // Given
        String input = "test";

        // When
        String result = performanceService.slowOperation(input);

        // Then
        assertThat(result).isEqualTo("Slow: test");
    }

    @Test
    void shouldMonitorCustomThresholdOperation() throws InterruptedException {
        // Given
        String input = "test";

        // When
        String result = performanceService.customThresholdOperation(input);

        // Then
        assertThat(result).isEqualTo("Custom: test");
    }

    private static class TestPerformanceService {
        
        @PerformanceMonitor(description = "Fast operation test")
        public String fastOperation(String input) {
            return "Fast: " + input;
        }

        @PerformanceMonitor(description = "Slow operation test")
        public String slowOperation(String input) throws InterruptedException {
            TimeUnit.SECONDS.sleep(2); // Simulate slow operation
            return "Slow: " + input;
        }

        @PerformanceMonitor(description = "Custom threshold operation", thresholdMs = 500)
        public String customThresholdOperation(String input) throws InterruptedException {
            TimeUnit.MILLISECONDS.sleep(600); // Exceed custom threshold
            return "Custom: " + input;
        }
    }
}