package helloworld.infrastructure.monitoring;

import org.apache.logging.log4j.ThreadContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Map;
import java.util.UUID;

public class LoggingConfig {
    private static final Logger logger = LogManager.getLogger(LoggingConfig.class);
    private static final ObjectMapper mapper = new ObjectMapper();
    
    public static void initializeRequestContext() {
        ThreadContext.put("correlationId", UUID.randomUUID().toString());
        ThreadContext.put("timestamp", String.valueOf(System.currentTimeMillis()));
    }
    
    public static void clearRequestContext() {
        ThreadContext.clearAll();
    }
    
    public static void addToContext(String key, String value) {
        ThreadContext.put(key, value);
    }
    
    public static void logBusinessEvent(String event, Map<String, Object> context) {
        try {
            logger.info("Business event: {} - Context: {}", event, mapper.writeValueAsString(context));
        } catch (Exception e) {
            logger.error("Error logging business event", e);
        }
    }
    
    public static void logSecurityEvent(String event, Map<String, Object> context) {
        try {
            logger.warn("Security event: {} - Context: {}", event, mapper.writeValueAsString(context));
        } catch (Exception e) {
            logger.error("Error logging security event", e);
        }
    }
    
    public static void logMetric(String metric, double value, Map<String, String> dimensions) {
        try {
            logger.info("Metric: {} - Value: {} - Dimensions: {}", 
                metric, value, mapper.writeValueAsString(dimensions));
        } catch (Exception e) {
            logger.error("Error logging metric", e);
        }
    }
    
    public static void logError(String message, Throwable error, Map<String, Object> context) {
        try {
            logger.error("Error: {} - Context: {} - Exception: {}", 
                message, mapper.writeValueAsString(context), error.getMessage(), error);
        } catch (Exception e) {
            logger.error("Error logging error event", e);
        }
    }
}