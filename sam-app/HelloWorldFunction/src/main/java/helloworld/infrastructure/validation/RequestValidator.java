package helloworld.infrastructure.validation;

import helloworld.exception.BusinessException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

import java.util.Set;
import java.util.stream.Collectors;

public class RequestValidator {
    private static final Validator validator = ValidationConfig.getValidator();

    public static <T> void validate(T request) {
        Set<ConstraintViolation<T>> violations = validator.validate(request);
        if (!violations.isEmpty()) {
            String errorMessage = violations.stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining(", "));
            throw new BusinessException(errorMessage);
        }
    }
}