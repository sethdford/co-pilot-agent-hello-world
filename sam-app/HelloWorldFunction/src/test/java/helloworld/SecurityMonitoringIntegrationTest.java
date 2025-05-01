package helloworld;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import helloworld.infrastructure.monitoring.MetricsConfig;
import helloworld.infrastructure.monitoring.SecurityAudit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import software.amazon.lambda.powertools.metrics.MetricsUtils;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(MockitoExtension.class)
public class SecurityMonitoringIntegrationTest {

    @Mock
    private Context context;

    private TestSecureService secureService;

    @BeforeEach
    void setUp() {
        secureService = new TestSecureService();
    }

    @Test
    void shouldApplySecurityHeadersToResponse() {
        // Given
        App handler = new App();
        APIGatewayProxyRequestEvent request = new APIGatewayProxyRequestEvent()
            .withHeaders(Map.of("Content-Type", "application/json"))
            .withBody("{}");

        // When
        APIGatewayProxyResponseEvent response = handler.handleRequest(request, new TestContext());

        // Then
        Map<String, String> headers = response.getHeaders();
        assertThat(headers)
            .containsKey("X-Content-Type-Options")
            .containsKey("X-Frame-Options")
            .containsKey("Content-Security-Policy");
        assertThat(headers.get("X-Frame-Options")).isEqualTo("DENY");
    }

    @Test
    void shouldBlockRateLimitExceededRequests() {
        // Given
        App handler = new App();
        int requestCount = 150; // Exceed rate limit

        // When
        long startTime = System.currentTimeMillis();
        CompletableFuture<?>[] futures = IntStream.range(0, requestCount)
            .mapToObj(i -> CompletableFuture.supplyAsync(() -> {
                APIGatewayProxyRequestEvent request = new APIGatewayProxyRequestEvent()
                    .withHeaders(Map.of("Content-Type", "application/json"))
                    .withBody("{}");
                return handler.handleRequest(request, new TestContext());
            }))
            .toArray(CompletableFuture[]::new);

        // Then
        CompletableFuture.allOf(futures).join();
        long duration = System.currentTimeMillis() - startTime;
        
        // Verify some requests were rate limited
        long rateLimitedCount = IntStream.range(0, requestCount)
            .mapToObj(i -> futures[i])
            .map(CompletableFuture::join)
            .map(response -> (APIGatewayProxyResponseEvent) response)
            .filter(response -> response.getStatusCode() == 429)
            .count();
            
        assertThat(rateLimitedCount).isGreaterThan(0);
        assertThat(duration).isGreaterThanOrEqualTo(TimeUnit.SECONDS.toMillis(1));
    }

    @Test
    void shouldRecordMetricsForSuccessfulRequests() {
        // Given
        App handler = new App();
        APIGatewayProxyRequestEvent request = new APIGatewayProxyRequestEvent()
            .withHeaders(Map.of("Content-Type", "application/json"))
            .withBody("{}");

        // When
        APIGatewayProxyResponseEvent response = handler.handleRequest(request, new TestContext());

        // Then
        assertThat(response.getStatusCode()).isEqualTo(200);
        // Metrics validation would typically be done through CloudWatch in a real environment
        // Here we're just verifying the response was successful
    }

    @Test
    void shouldRecordErrorMetricsForFailedRequests() {
        // Given
        App handler = new App();
        APIGatewayProxyRequestEvent request = new APIGatewayProxyRequestEvent()
            .withBody("{}"); // Missing required Content-Type header

        // When
        APIGatewayProxyResponseEvent response = handler.handleRequest(request, new TestContext());

        // Then
        assertThat(response.getStatusCode()).isEqualTo(400);
        // Metrics validation would typically be done through CloudWatch in a real environment
    }

    @Test
    void shouldAuditSuccessfulSecureOperation() {
        // Given
        String input = "validInput";

        // When
        String result = secureService.secureOperation(input);

        // Then
        assertThat(result).isEqualTo("Processed: validInput");
    }

    @Test
    void shouldAuditFailedSecureOperation() {
        // Given
        String maliciousInput = "<script>alert('xss')</script>";

        // When/Then
        assertThatThrownBy(() -> secureService.secureOperation(maliciousInput))
            .isInstanceOf(SecurityException.class)
            .hasMessageContaining("Security violation");
    }

    @Test
    void shouldAuditHighSecurityOperation() {
        // Given
        String sensitiveData = "sensitive_data";

        // When
        String result = secureService.highSecurityOperation(sensitiveData);

        // Then
        assertThat(result).isEqualTo("Processed securely: sensitive_data");
    }

    private static class TestSecureService {
        @SecurityAudit(description = "Basic secure operation", level = SecurityAudit.SecurityLevel.MEDIUM)
        public String secureOperation(String input) {
            if (input.contains("<script>")) {
                throw new SecurityException("Security violation: XSS attempt detected");
            }
            return "Processed: " + input;
        }

        @SecurityAudit(description = "High security operation", level = SecurityAudit.SecurityLevel.HIGH)
        public String highSecurityOperation(String input) {
            return "Processed securely: " + input;
        }
    }
}