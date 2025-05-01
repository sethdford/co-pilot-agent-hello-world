package helloworld.infrastructure.monitoring;

import com.amazonaws.xray.AWSXRay;
import lombok.extern.log4j.Log4j2;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;

import javax.inject.Singleton;
import java.util.Arrays;

@Aspect
@Singleton
@Log4j2
public class SecurityMonitoringAspect {
    
    @Pointcut("@annotation(helloworld.infrastructure.monitoring.SecurityAudit)")
    public void securityAuditPointcut() {}
    
    @Around("securityAuditPointcut()")
    public Object monitorSecurityEvent(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().getName();
        long startTime = System.currentTimeMillis();
        
        try {
            AWSXRay.beginSubsegment("SecurityAudit-" + methodName);
            
            // Log security event
            log.info("Security event - Method: {}, Args: {}", 
                    methodName, 
                    Arrays.toString(joinPoint.getArgs()));
            
            Object result = joinPoint.proceed();
            
            // Record successful execution
            AWSXRay.getCurrentSubsegment().putMetadata(
                "security_event", 
                "success",
                methodName
            );
            
            return result;
        } catch (SecurityException ex) {
            // Record security violation
            log.error("Security violation in {}: {}", methodName, ex.getMessage());
            AWSXRay.getCurrentSubsegment().putMetadata(
                "security_violation",
                "failure",
                ex.getMessage()
            );
            throw ex;
        } finally {
            long duration = System.currentTimeMillis() - startTime;
            log.info("Security audit completed for {} in {}ms", methodName, duration);
            AWSXRay.endSubsegment();
        }
    }
}