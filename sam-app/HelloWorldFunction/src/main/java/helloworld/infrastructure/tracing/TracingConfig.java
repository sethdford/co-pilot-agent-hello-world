package helloworld.infrastructure.tracing;

import com.amazonaws.xray.AWSXRay;
import com.amazonaws.xray.entities.Subsegment;
import software.amazon.lambda.powertools.tracing.Tracing;

import java.util.Map;
import java.util.function.Supplier;

public class TracingConfig {
    
    public static <T> T traceMethod(String name, Supplier<T> operation) {
        Subsegment subsegment = AWSXRay.beginSubsegment(name);
        try {
            T result = operation.get();
            subsegment.putMetadata("status", "success");
            return result;
        } catch (Exception e) {
            subsegment.putMetadata("status", "error");
            subsegment.putMetadata("error.message", e.getMessage());
            subsegment.putMetadata("error.type", e.getClass().getName());
            throw e;
        } finally {
            AWSXRay.endSubsegment();
        }
    }
    
    public static void addBusinessContext(String key, Object value) {
        if (AWSXRay.getCurrentSegment() != null) {
            AWSXRay.getCurrentSegment().putMetadata("business", key, value);
        }
    }
    
    public static void addErrorContext(Throwable error) {
        if (AWSXRay.getCurrentSegment() != null) {
            AWSXRay.getCurrentSegment().putMetadata("error", Map.of(
                "message", error.getMessage(),
                "type", error.getClass().getName(),
                "stackTrace", error.getStackTrace()
            ));
        }
    }
}