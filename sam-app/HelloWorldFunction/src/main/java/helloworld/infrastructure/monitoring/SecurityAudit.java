package helloworld.infrastructure.monitoring;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface SecurityAudit {
    String description() default "";
    SecurityLevel level() default SecurityLevel.MEDIUM;
    
    enum SecurityLevel {
        LOW,
        MEDIUM,
        HIGH,
        CRITICAL
    }
}