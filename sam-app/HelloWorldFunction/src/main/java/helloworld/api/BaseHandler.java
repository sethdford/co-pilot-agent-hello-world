package helloworld.api;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import helloworld.exception.BusinessException;
import helloworld.exception.SecurityException;
import helloworld.exception.ValidationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import software.amazon.lambda.powertools.logging.Logging;
import software.amazon.lambda.powertools.metrics.Metrics;
import software.amazon.lambda.powertools.metrics.MetricsLogger;
import software.amazon.lambda.powertools.tracing.Tracing;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Base handler for all Lambda functions with standardized error handling and logging.
 * Provides common functionality for request processing, validation, and response formatting.
 */
public abstract class BaseHandler implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {
    private static final Logger logger = LogManager.getLogger(BaseHandler.class);
    private static final String CONTENT_TYPE = "application/json";
    private static boolean isColdStart = true;
    protected final MetricsLogger metricsLogger = Metrics.getMetricsLogger();

    /**
     * Handle the Lambda function request with standardized error handling and logging.
     *
     * @param input The API Gateway request event
     * @param context The Lambda context
     * @return APIGatewayProxyResponseEvent response
     */
    @Override
    @Logging(logEvent = true)
    @Tracing
    @Metrics(namespace = "HelloWorld")
    public APIGatewayProxyResponseEvent handleRequest(final APIGatewayProxyRequestEvent input, final Context context) {
        String correlationId = generateCorrelationId(context);
        
        // Record cold start metrics
        if (isColdStart) {
            logger.info("Cold start detected for function: {}", context.getFunctionName());
            metricsLogger.putMetric("ColdStart", 1.0);
            isColdStart = false;
        }

        try {
            // Pre-processing and validation
            logger.info("Processing request with correlationId: {}", correlationId);
            preProcessRequest(input, correlationId);
            
            // Process the business logic
            APIGatewayProxyResponseEvent result = processRequest(input, context, correlationId);
            
            // Record successful request metric
            metricsLogger.putMetric("SuccessfulRequests", 1.0);
            
            return result;
        } catch (ValidationException e) {
            logger.warn("Validation error processing request: {}", e.getMessage());
            metricsLogger.putMetric("ValidationErrors", 1.0);
            return ErrorResponse.of(e);
        } catch (BusinessException e) {
            logger.error("Business error processing request: {}, severity: {}", 
                    e.getMessage(), e.getSeverity());
            metricsLogger.putMetric("BusinessErrors", 1.0);
            return ErrorResponse.of(e);
        } catch (SecurityException e) {
            logger.error("Security exception: {}", e.getMessage());
            metricsLogger.putMetric("SecurityViolations", 1.0);
            return ErrorResponse.of(e);
        } catch (Exception e) {
            logger.error("Unexpected error processing request", e);
            metricsLogger.putMetric("SystemErrors", 1.0);
            return ErrorResponse.of(e);
        } finally {
            // Record latency or other post-processing metrics
            recordMetrics(context);
        }
    }

    /**
     * Process the business logic for this specific Lambda function.
     * Must be implemented by each concrete handler.
     *
     * @param input The API Gateway request event
     * @param context The Lambda context
     * @param correlationId The correlation ID for request tracing
     * @return APIGatewayProxyResponseEvent response
     */
    protected abstract APIGatewayProxyResponseEvent processRequest(
            APIGatewayProxyRequestEvent input,
            Context context,
            String correlationId) throws Exception;

    /**
     * Pre-process and validate the incoming request.
     * Override this method in concrete handlers to add specific validation.
     *
     * @param input The API Gateway request event
     * @param correlationId The correlation ID for request tracing
     * @throws ValidationException if the request fails validation
     */
    protected void preProcessRequest(APIGatewayProxyRequestEvent input, String correlationId) throws ValidationException {
        // Default implementation validates content type if present
        Map<String, String> headers = Optional.ofNullable(input.getHeaders())
                .orElse(new HashMap<>());

        String contentType = Optional.ofNullable(headers.get("Content-Type"))
                .orElse("");

        if (!contentType.isEmpty() && !contentType.contains(CONTENT_TYPE)) {
            throw new ValidationException("Invalid Content-Type. Expected application/json");
        }
    }

    /**
     * Generate or extract a correlation ID for request tracing.
     *
     * @param context The Lambda context
     * @return String correlation ID
     */
    protected String generateCorrelationId(Context context) {
        return Optional.ofNullable(context.getAwsRequestId())
                .orElse(UUID.randomUUID().toString());
    }

    /**
     * Record metrics for the request.
     * Override this method in concrete handlers to add specific metrics.
     *
     * @param context The Lambda context
     */
    protected void recordMetrics(Context context) {
        // Default implementation does nothing
    }
}