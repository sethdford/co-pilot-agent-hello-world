package helloworld.infrastructure.monitoring;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import software.amazon.cloudwatchlogs.emf.logger.MetricsLogger;
import software.amazon.cloudwatchlogs.emf.model.DimensionSet;
import software.amazon.cloudwatchlogs.emf.model.Unit;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Aspect
@Singleton
public class PerformanceMonitoringAspect {
    
    private final MeterRegistry meterRegistry;
    private final MetricsLogger metricsLogger;

    @Inject
    public PerformanceMonitoringAspect(MeterRegistry meterRegistry, MetricsLogger metricsLogger) {
        this.meterRegistry = meterRegistry;
        this.metricsLogger = metricsLogger;
    }

    @Around("@annotation(monitored)")
    public Object monitorPerformance(ProceedingJoinPoint joinPoint, Monitored monitored) throws Throwable {
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        Timer.Sample sample = Timer.start(meterRegistry);
        
        try {
            Object result = joinPoint.proceed();
            recordSuccess(methodName, className, sample);
            return result;
        } catch (Exception e) {
            recordError(methodName, className, sample, e);
            throw e;
        }
    }

    private void recordSuccess(String methodName, String className, Timer.Sample sample) {
        Duration duration = Duration.ofNanos(sample.stop(Timer.builder("method.duration")
            .tag("class", className)
            .tag("method", methodName)
            .tag("status", "success")
            .register(meterRegistry)));

        metricsLogger.putMetric("MethodDuration", duration.toMillis(), Unit.MILLISECONDS);
        metricsLogger.putDimensions(DimensionSet.of(
            "Service", className,
            "Operation", methodName,
            "Status", "Success"
        ));
        metricsLogger.flush();
    }

    private void recordError(String methodName, String className, Timer.Sample sample, Exception e) {
        Duration duration = Duration.ofNanos(sample.stop(Timer.builder("method.duration")
            .tag("class", className)
            .tag("method", methodName)
            .tag("status", "error")
            .tag("error.type", e.getClass().getSimpleName())
            .register(meterRegistry)));

        metricsLogger.putMetric("MethodDuration", duration.toMillis(), Unit.MILLISECONDS);
        metricsLogger.putMetric("Errors", 1.0, Unit.COUNT);
        metricsLogger.putDimensions(DimensionSet.of(
            "Service", className,
            "Operation", methodName,
            "Status", "Error",
            "ErrorType", e.getClass().getSimpleName()
        ));
        metricsLogger.flush();
    }
}