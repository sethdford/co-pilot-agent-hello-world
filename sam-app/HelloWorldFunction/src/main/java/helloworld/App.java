package helloworld;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import helloworld.api.ApiResponse;
import helloworld.application.GreetingService;
import helloworld.di.AppComponent;
import helloworld.di.DaggerAppComponent;
import helloworld.domain.LocationProvider;
import helloworld.exception.BusinessException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import software.amazon.lambda.powertools.logging.Logging;
import software.amazon.lambda.powertools.metrics.Metrics;
import software.amazon.lambda.powertools.metrics.MetricsLogger;
import software.amazon.lambda.powertools.tracing.Tracing;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static software.amazon.lambda.powertools.tracing.CaptureMode.DISABLED;

public class App implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {
    private static final Logger logger = LogManager.getLogger(App.class);
    private static final String CONTENT_TYPE = "application/json";
    private final GreetingService greetingService;
    private static boolean isColdStart = true;
    private final MetricsLogger metricsLogger = Metrics.getMetricsLogger();

    // Constructor for production use
    public App() {
        AppComponent appComponent = DaggerAppComponent.create();
        this.greetingService = appComponent.greetingService();
        if (isColdStart) {
            metricsLogger.putMetric("ColdStart", 1.0);
            isColdStart = false;
        }
    }

    // Constructor for testing
    App(LocationProvider locationProvider) {
        this.greetingService = new GreetingService(locationProvider);
    }

    @Override
    @Logging(logEvent = true)
    @Tracing
    @Metrics(namespace = "HelloWorld")
    public APIGatewayProxyResponseEvent handleRequest(final APIGatewayProxyRequestEvent input, final Context context) {
        try {
            logger.info("Processing request");
            
            // Request validation
            validateRequest(input);
            metricsLogger.putMetric("ValidRequests", 1.0);
            
            // Add correlation ID for tracing
            String correlationId = Optional.ofNullable(context.getAwsRequestId())
                .orElse("unknown");
            logger.info("CorrelationId: {}", correlationId);

            return ApiResponse.success(greetingService.createGreeting());
        } catch (BusinessException e) {
            logger.error("Business error processing request", e);
            metricsLogger.putMetric("BusinessErrors", 1.0);
            return ApiResponse.error(e);
        } catch (Exception e) {
            logger.error("Unexpected error processing request", e);
            metricsLogger.putMetric("SystemErrors", 1.0);
            return ApiResponse.error(e);
        }
    }

    private void validateRequest(APIGatewayProxyRequestEvent input) {
        // Validate required headers
        Map<String, String> headers = Optional.ofNullable(input.getHeaders())
            .orElseThrow(() -> new BusinessException("Missing required headers"));

        String contentType = Optional.ofNullable(headers.get("Content-Type"))
            .orElse("");

        if (!contentType.isEmpty() && !contentType.contains(CONTENT_TYPE)) {
            throw new BusinessException("Invalid Content-Type. Expected application/json");
        }
    }
}