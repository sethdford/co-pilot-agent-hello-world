package helloworld.exception;

import lombok.Getter;

/**
 * Exception thrown when a security violation occurs.
 * Used for authentication failures, authorization issues, and other security concerns.
 */
@Getter
public class SecurityException extends RuntimeException {
    private final SecurityViolationType violationType;
    private final String resourceId;

    /**
     * Create a new SecurityException with a violation type.
     *
     * @param message The exception message
     * @param violationType The type of security violation
     */
    public SecurityException(String message, SecurityViolationType violationType) {
        super(message);
        this.violationType = violationType;
        this.resourceId = null;
    }

    /**
     * Create a new SecurityException with a violation type and resource ID.
     *
     * @param message The exception message
     * @param violationType The type of security violation
     * @param resourceId The ID of the resource that was subject to the security violation
     */
    public SecurityException(String message, SecurityViolationType violationType, String resourceId) {
        super(message);
        this.violationType = violationType;
        this.resourceId = resourceId;
    }

    /**
     * Enum representing different types of security violations.
     */
    public enum SecurityViolationType {
        AUTHENTICATION_FAILED,
        UNAUTHORIZED_ACCESS,
        INVALID_TOKEN,
        EXPIRED_TOKEN,
        INSUFFICIENT_PERMISSIONS,
        INPUT_VALIDATION_FAILURE,
        RATE_LIMIT_EXCEEDED,
        SUSPICIOUS_ACTIVITY
    }
}