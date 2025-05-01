package helloworld.di;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import helloworld.infrastructure.monitoring.PerformanceMonitoringAspect;
import io.micrometer.core.instrument.MeterRegistry;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class MonitoringSecurityModule_ProvidePerformanceMonitoringAspectFactory implements Factory<PerformanceMonitoringAspect> {
  private final MonitoringSecurityModule module;

  private final Provider<MeterRegistry> meterRegistryProvider;

  public MonitoringSecurityModule_ProvidePerformanceMonitoringAspectFactory(
      MonitoringSecurityModule module, Provider<MeterRegistry> meterRegistryProvider) {
    this.module = module;
    this.meterRegistryProvider = meterRegistryProvider;
  }

  @Override
  public PerformanceMonitoringAspect get() {
    return providePerformanceMonitoringAspect(module, meterRegistryProvider.get());
  }

  public static MonitoringSecurityModule_ProvidePerformanceMonitoringAspectFactory create(
      MonitoringSecurityModule module, Provider<MeterRegistry> meterRegistryProvider) {
    return new MonitoringSecurityModule_ProvidePerformanceMonitoringAspectFactory(module, meterRegistryProvider);
  }

  public static PerformanceMonitoringAspect providePerformanceMonitoringAspect(
      MonitoringSecurityModule instance, MeterRegistry meterRegistry) {
    return Preconditions.checkNotNullFromProvides(instance.providePerformanceMonitoringAspect(meterRegistry));
  }
}
