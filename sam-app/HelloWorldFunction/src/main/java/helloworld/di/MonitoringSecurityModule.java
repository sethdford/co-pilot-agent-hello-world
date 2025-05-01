package helloworld.di;

import dagger.Module;
import dagger.Provides;
import helloworld.infrastructure.monitoring.PerformanceMonitoringAspect;
import helloworld.infrastructure.monitoring.SecurityMonitoringAspect;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;

import javax.inject.Singleton;

@Module
public class MonitoringSecurityModule {
    
    @Provides
    @Singleton
    public MeterRegistry provideMeterRegistry() {
        return new SimpleMeterRegistry();
    }

    @Provides
    @Singleton
    public PerformanceMonitoringAspect providePerformanceMonitoringAspect(MeterRegistry meterRegistry) {
        return new PerformanceMonitoringAspect(meterRegistry);
    }
    
    @Provides
    @Singleton
    public SecurityMonitoringAspect provideSecurityAspect() {
        return new SecurityMonitoringAspect();
    }
}