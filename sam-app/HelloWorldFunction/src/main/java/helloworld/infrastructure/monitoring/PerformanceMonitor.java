package helloworld.infrastructure.monitoring;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface PerformanceMonitor {
    String description() default "";
    long thresholdMs() default 1000;
    boolean alertOnExceedThreshold() default true;
}