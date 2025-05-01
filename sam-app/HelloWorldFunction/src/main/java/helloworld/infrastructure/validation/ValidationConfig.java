package helloworld.infrastructure.validation;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

public class ValidationConfig {
    private static final ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
    private static final Validator validator = factory.getValidator();
    
    public static Validator getValidator() {
        return validator;
    }
    
    // Custom validation groups
    public interface Create {}
    public interface Update {}
    public interface Delete {}
}