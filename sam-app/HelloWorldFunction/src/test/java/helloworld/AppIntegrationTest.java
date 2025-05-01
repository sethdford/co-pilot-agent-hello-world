package helloworld;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.Mockito.mock;

@Tag("IntegrationTest")
@Testcontainers
class AppIntegrationTest {
    private WireMockServer wireMockServer;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private App app;
    private Context context;

    @BeforeEach
    void setup() {
        // Start WireMock to mock external checkip service with fixed delay for latency testing
        wireMockServer = new WireMockServer(wireMockConfig()
            .dynamicPort()
            .asynchronousResponseEnabled(true));
        wireMockServer.start();
        configureFor("localhost", wireMockServer.port());

        // Configure mock response with latency simulation
        stubFor(get(urlEqualTo("/"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withBody("192.168.1.1")
                        .withFixedDelay(50))); // 50ms fixed delay

        app = new App();
        context = mock(Context.class);
    }

    @AfterEach
    void tearDown() {
        wireMockServer.stop();
    }

    @Test
    void should_ReturnSuccessfulResponse_When_ExternalServiceAvailable() throws Exception {
        // Given
        var input = new APIGatewayProxyRequestEvent()
            .withHeaders(Map.of("Content-Type", "application/json"));

        // When
        APIGatewayProxyResponseEvent response = app.handleRequest(input, context);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(200);
        
        Map<String, String> responseBody = objectMapper.readValue(
            response.getBody(), 
            new TypeReference<Map<String, String>>() {}
        );
        
        assertThat(responseBody)
            .containsKey("message")
            .containsKey("location")
            .hasEntrySatisfying("message", msg -> assertThat(msg).isEqualTo("hello world"))
            .hasEntrySatisfying("location", loc -> assertThat(loc).isEqualTo("192.168.1.1"));

        verify(getRequestedFor(urlEqualTo("/")));
    }

    @Test
    void should_ReturnError_When_InvalidContentType() throws Exception {
        // Given
        var input = new APIGatewayProxyRequestEvent()
            .withHeaders(Map.of("Content-Type", "text/plain"));

        // When
        APIGatewayProxyResponseEvent response = app.handleRequest(input, context);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(400);
        
        Map<String, String> errorBody = objectMapper.readValue(
            response.getBody(), 
            new TypeReference<Map<String, String>>() {}
        );
        
        assertThat(errorBody)
            .containsEntry("error", "Bad Request")
            .containsEntry("message", "Invalid Content-Type. Expected application/json");

        verify(exactly(0), getRequestedFor(urlEqualTo("/"))); // Ensure external service was not called
    }

    @Test
    void should_ReturnError_When_ExternalServiceFails() throws Exception {
        // Given
        stubFor(get(urlEqualTo("/"))
                .willReturn(aResponse()
                        .withStatus(500)
                        .withBody("Internal Server Error")));

        var input = new APIGatewayProxyRequestEvent()
            .withHeaders(Map.of("Content-Type", "application/json"));

        // When
        APIGatewayProxyResponseEvent response = app.handleRequest(input, context);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(400);
        
        Map<String, String> errorBody = objectMapper.readValue(
            response.getBody(), 
            new TypeReference<Map<String, String>>() {}
        );
        
        assertThat(errorBody)
            .containsEntry("error", "Bad Request")
            .containsKey("message");

        verify(getRequestedFor(urlEqualTo("/")));
    }

    @Test
    @Tag("Performance")
    void should_MeetLatencyRequirements_With_ExternalService() throws Exception {
        // Given
        var input = new APIGatewayProxyRequestEvent()
            .withHeaders(Map.of("Content-Type", "application/json"));
        Duration expectedLatency = Duration.ofMillis(200);

        // When
        long startTime = System.nanoTime();
        APIGatewayProxyResponseEvent response = app.handleRequest(input, context);
        Duration actualLatency = Duration.ofNanos(System.nanoTime() - startTime);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(200);
        assertThat(actualLatency).isLessThan(expectedLatency);
        verify(getRequestedFor(urlEqualTo("/")));
    }

    @Test
    void should_HandleConcurrentRequests() throws Exception {
        // Given
        var input = new APIGatewayProxyRequestEvent()
            .withHeaders(Map.of("Content-Type", "application/json"));
        int concurrentRequests = 10;

        // When/Then
        assertThatCode(() -> {
            var futures = IntStream.range(0, concurrentRequests)
                .parallel()
                .mapToObj(i -> CompletableFuture.supplyAsync(() -> 
                    app.handleRequest(input, context)))
                .toList();

            // Wait for all requests to complete
            CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new))
                .get(5, TimeUnit.SECONDS);

            // Verify all requests were successful
            futures.stream()
                .map(CompletableFuture::join)
                .forEach(response -> 
                    assertThat(response.getStatusCode()).isEqualTo(200));
        }).doesNotThrowAnyException();

        verify(exactly(concurrentRequests), getRequestedFor(urlEqualTo("/")));
    }
}