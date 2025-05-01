package helloworld.api;

import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import helloworld.exception.BusinessException;
import helloworld.exception.SecurityException;
import helloworld.exception.ValidationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

/**
 * Utility class for generating standardized error responses.
 */
public class ErrorResponse {
    private static final Logger logger = LogManager.getLogger(ErrorResponse.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Creates an appropriate API Gateway response based on the exception type.
     *
     * @param e The exception to convert to a response
     * @return APIGatewayProxyResponseEvent with appropriate status code and error details
     */
    public static APIGatewayProxyResponseEvent of(Exception e) {
        if (e instanceof ValidationException) {
            return createErrorResponse(400, "Validation Error", e.getMessage(), "VALIDATION_ERROR");
        } else if (e instanceof BusinessException) {
            BusinessException be = (BusinessException) e;
            switch (be.getSeverity()) {
                case HIGH:
                    return createErrorResponse(500, "Critical Business Error", be.getMessage(), "BUSINESS_ERROR_HIGH");
                case MEDIUM:
                    return createErrorResponse(400, "Business Error", be.getMessage(), "BUSINESS_ERROR_MEDIUM");
                case LOW:
                default:
                    return createErrorResponse(400, "Minor Business Error", be.getMessage(), "BUSINESS_ERROR_LOW");
            }
        } else if (e instanceof SecurityException) {
            return createErrorResponse(403, "Security Error", "Access denied", "SECURITY_ERROR");
        } else {
            logger.error("Unhandled exception", e);
            return createErrorResponse(500, "Internal Server Error", 
                "An unexpected error occurred. Please contact support with reference ID: " + generateErrorId(), 
                "INTERNAL_ERROR");
        }
    }

    private static APIGatewayProxyResponseEvent createErrorResponse(int statusCode, String title, String detail, String code) {
        Map<String, Object> errorBody = new HashMap<>();
        errorBody.put("title", title);
        errorBody.put("detail", detail);
        errorBody.put("code", code);
        errorBody.put("timestamp", System.currentTimeMillis());
        
        String body;
        try {
            body = objectMapper.writeValueAsString(errorBody);
        } catch (JsonProcessingException e) {
            logger.error("Error serializing error response", e);
            body = String.format("{\"title\":\"%s\",\"detail\":\"%s\",\"code\":\"%s\"}", title, detail, code);
        }
        
        return new APIGatewayProxyResponseEvent()
                .withStatusCode(statusCode)
                .withBody(body)
                .withHeaders(Map.of(
                    "Content-Type", "application/json",
                    "X-Error-Code", code
                ));
    }
    
    private static String generateErrorId() {
        return String.format("%016x", System.currentTimeMillis());
    }
}