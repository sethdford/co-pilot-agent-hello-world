package helloworld.exception;

import lombok.Getter;

import java.util.Collections;
import java.util.Map;

/**
 * Exception thrown when input validation fails.
 * Contains details about validation failures for specific fields.
 */
@Getter
public class ValidationException extends RuntimeException {
    private final Map<String, String> validationErrors;

    /**
     * Create a new ValidationException with a generic message.
     *
     * @param message The exception message
     */
    public ValidationException(String message) {
        super(message);
        this.validationErrors = Collections.emptyMap();
    }

    /**
     * Create a new ValidationException with field-specific validation errors.
     *
     * @param message The exception message
     * @param validationErrors Map of field names to error messages
     */
    public ValidationException(String message, Map<String, String> validationErrors) {
        super(message);
        this.validationErrors = Collections.unmodifiableMap(validationErrors);
    }
}