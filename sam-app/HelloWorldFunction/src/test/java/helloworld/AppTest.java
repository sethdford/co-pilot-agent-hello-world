package helloworld;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.amazonaws.xray.AWSXRay;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import helloworld.domain.LocationProvider;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

@Tag("UnitTest")
class AppTest {
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setup() {
        if(null == System.getenv("LAMBDA_TASK_ROOT")) {
            AWSXRay.beginSegment("test");
        }
    }

    @AfterEach
    void tearDown() {
        if (AWSXRay.getCurrentSubsegmentOptional().isPresent()) {
            AWSXRay.endSubsegment();
        }
        if(null == System.getenv("LAMBDA_TASK_ROOT")) {
            AWSXRay.endSegment();
        }
    }

    @Test
    void should_ReturnSuccessfulResponse_When_ValidRequest() throws Exception {
        // Given
        LocationProvider locationProvider = () -> "127.0.0.1";
        var app = new App(locationProvider);
        var input = new APIGatewayProxyRequestEvent()
            .withHeaders(Map.of("Content-Type", "application/json"));
        var context = mock(Context.class);

        // When
        APIGatewayProxyResponseEvent result = app.handleRequest(input, context);

        // Then
        assertThat(result.getStatusCode()).isEqualTo(200);
        assertThat(result.getHeaders())
            .isNotNull()
            .containsKey("Content-Type")
            .containsEntry("Content-Type", "application/json");

        Map<String, String> responseBody = objectMapper.readValue(
            result.getBody(), 
            new TypeReference<Map<String, String>>() {}
        );
        
        assertThat(responseBody)
            .containsKey("message")
            .containsKey("location")
            .containsEntry("message", "hello world")
            .containsEntry("location", "127.0.0.1");
    }

    @Test
    void should_ReturnError_When_InvalidContentType() throws Exception {
        // Given
        LocationProvider locationProvider = () -> "127.0.0.1";
        var app = new App(locationProvider);
        var input = new APIGatewayProxyRequestEvent()
            .withHeaders(Map.of("Content-Type", "text/plain"));
        var context = mock(Context.class);

        // When
        APIGatewayProxyResponseEvent result = app.handleRequest(input, context);

        // Then
        assertThat(result.getStatusCode()).isEqualTo(400);
        
        Map<String, String> errorBody = objectMapper.readValue(
            result.getBody(), 
            new TypeReference<Map<String, String>>() {}
        );
        
        assertThat(errorBody)
            .containsEntry("error", "Bad Request")
            .containsKey("message");
    }

    @Test
    void should_HandleError_When_LocationProviderFails() throws Exception {
        // Given
        LocationProvider locationProvider = () -> { 
            throw new IOException("Simulated error"); 
        };
        var app = new App(locationProvider);
        var input = new APIGatewayProxyRequestEvent()
            .withHeaders(Map.of("Content-Type", "application/json"));
        var context = mock(Context.class);

        // When
        APIGatewayProxyResponseEvent result = app.handleRequest(input, context);

        // Then
        assertThat(result.getStatusCode()).isEqualTo(400);
        assertThat(result.getHeaders())
            .isNotNull()
            .containsKey("Content-Type");
        
        Map<String, String> errorBody = objectMapper.readValue(
            result.getBody(), 
            new TypeReference<Map<String, String>>() {}
        );
        
        assertThat(errorBody)
            .containsEntry("error", "Bad Request")
            .containsKey("message");
    }

    @Test
    @Tag("Performance")
    void should_MeetLatencyRequirements() {
        // Given
        LocationProvider locationProvider = () -> "127.0.0.1";
        var app = new App(locationProvider);
        var input = new APIGatewayProxyRequestEvent()
            .withHeaders(Map.of("Content-Type", "application/json"));
        var context = mock(Context.class);
        int requestCount = 1000;
        Duration expectedP95 = Duration.ofMillis(500);

        // When
        var latencies = IntStream.range(0, requestCount)
            .mapToObj(i -> {
                long start = System.nanoTime();
                app.handleRequest(input, context);
                return Duration.ofNanos(System.nanoTime() - start);
            })
            .sorted()
            .toList();

        // Then
        Duration p95 = latencies.get((int)(requestCount * 0.95));
        assertThat(p95).isLessThan(expectedP95);
    }
}