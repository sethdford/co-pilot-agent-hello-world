package helloworld.infrastructure.monitoring;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import io.micrometer.core.instrument.MeterRegistry;
import javax.annotation.processing.Generated;
import javax.inject.Provider;
import software.amazon.cloudwatchlogs.emf.logger.MetricsLogger;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava"
})
public final class PerformanceMonitoringAspect_Factory implements Factory<PerformanceMonitoringAspect> {
  private final Provider<MeterRegistry> meterRegistryProvider;

  private final Provider<MetricsLogger> metricsLoggerProvider;

  public PerformanceMonitoringAspect_Factory(Provider<MeterRegistry> meterRegistryProvider,
      Provider<MetricsLogger> metricsLoggerProvider) {
    this.meterRegistryProvider = meterRegistryProvider;
    this.metricsLoggerProvider = metricsLoggerProvider;
  }

  @Override
  public PerformanceMonitoringAspect get() {
    return newInstance(meterRegistryProvider.get(), metricsLoggerProvider.get());
  }

  public static PerformanceMonitoringAspect_Factory create(
      Provider<MeterRegistry> meterRegistryProvider,
      Provider<MetricsLogger> metricsLoggerProvider) {
    return new PerformanceMonitoringAspect_Factory(meterRegistryProvider, metricsLoggerProvider);
  }

  public static PerformanceMonitoringAspect newInstance(MeterRegistry meterRegistry,
      MetricsLogger metricsLogger) {
    return new PerformanceMonitoringAspect(meterRegistry, metricsLogger);
  }
}
