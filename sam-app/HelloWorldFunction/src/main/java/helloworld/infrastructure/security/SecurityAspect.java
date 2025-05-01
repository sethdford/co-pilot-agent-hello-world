package helloworld.infrastructure.security;

import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import helloworld.exception.BusinessException;
import helloworld.infrastructure.validation.RequestValidator;
import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RequestNotPermitted;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Map;

@Aspect
public class SecurityAspect {
    private static final Logger logger = LogManager.getLogger(SecurityAspect.class);
    private final RateLimiter rateLimiter;

    public SecurityAspect() {
        this.rateLimiter = RateLimiter.ofDefaults("api");
    }

    @Pointcut("@annotation(com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent)")
    public void apiGatewayRequest() {}

    @Around("apiGatewayRequest()")
    public Object secureRequest(ProceedingJoinPoint joinPoint) throws Throwable {
        try {
            // Apply rate limiting
            rateLimiter.acquirePermission();

            // Get the request object
            Object[] args = joinPoint.getArgs();
            if (args.length > 0 && args[0] instanceof APIGatewayProxyRequestEvent) {
                APIGatewayProxyRequestEvent request = (APIGatewayProxyRequestEvent) args[0];

                // Validate and sanitize input
                validateAndSanitizeRequest(request);

                // Execute the method
                Object result = joinPoint.proceed();

                // Add security headers to response
                if (result instanceof APIGatewayProxyResponseEvent) {
                    APIGatewayProxyResponseEvent response = (APIGatewayProxyResponseEvent) result;
                    response.setHeaders(addSecurityHeaders(response.getHeaders()));
                    return response;
                }
                return result;
            }
            return joinPoint.proceed();
        } catch (RequestNotPermitted e) {
            logger.warn("Rate limit exceeded");
            return new APIGatewayProxyResponseEvent()
                    .withStatusCode(429)
                    .withBody("{\"error\":\"Too many requests\"}")
                    .withHeaders(SecurityHeaders.getSecurityHeaders());
        }
    }

    private void validateAndSanitizeRequest(APIGatewayProxyRequestEvent request) {
        // Validate headers
        Map<String, String> headers = request.getHeaders();
        if (headers == null || !headers.containsKey("Content-Type")) {
            throw new BusinessException("Missing required headers");
        }

        // Sanitize body if present
        String body = request.getBody();
        if (body != null) {
            request.setBody(InputSanitizer.sanitize(body));
        }

        // Sanitize path parameters
        Map<String, String> pathParams = request.getPathParameters();
        if (pathParams != null) {
            pathParams.replaceAll((key, value) -> InputSanitizer.sanitize(value));
        }
    }

    private Map<String, String> addSecurityHeaders(Map<String, String> existingHeaders) {
        Map<String, String> headers = existingHeaders != null ? existingHeaders : Map.of();
        return Map.of(
            "X-Content-Type-Options", "nosniff",
            "X-Frame-Options", "DENY",
            "X-XSS-Protection", "1; mode=block",
            "Cache-Control", "no-store",
            "Content-Security-Policy", "default-src 'none'",
            "Strict-Transport-Security", "max-age=31536000; includeSubDomains"
        );
    }
}