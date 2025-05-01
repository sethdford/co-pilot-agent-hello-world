package helloworld.exception;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {
    private final String code;
    private final String message;
    private final ExceptionSeverity severity;

    public BusinessException(String code, String message, ExceptionSeverity severity) {
        super(message);
        this.code = code;
        this.message = message;
        this.severity = severity;
    }

    public BusinessException(String message) {
        this("BUSINESS_ERROR", message, ExceptionSeverity.HIGH);
    }

    public enum ExceptionSeverity {
        LOW,
        MEDIUM,
        HIGH
    }
}