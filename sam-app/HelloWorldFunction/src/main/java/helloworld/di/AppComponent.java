package helloworld.di;

import dagger.Component;
import helloworld.App;
import helloworld.infrastructure.monitoring.MetricsConfig;
import helloworld.infrastructure.monitoring.PerformanceMonitoringAspect;
import helloworld.infrastructure.monitoring.SecurityMonitoringAspect;
import helloworld.application.GreetingService;

import javax.inject.Singleton;

@Singleton
@Component(modules = {
    AppModule.class,
    MonitoringSecurityModule.class
})
public interface AppComponent {
    App buildApp();
    MetricsConfig getMetricsConfig();
    PerformanceMonitoringAspect getPerformanceMonitoringAspect();
    SecurityMonitoringAspect getSecurityMonitoringAspect();
    GreetingService greetingService();
}