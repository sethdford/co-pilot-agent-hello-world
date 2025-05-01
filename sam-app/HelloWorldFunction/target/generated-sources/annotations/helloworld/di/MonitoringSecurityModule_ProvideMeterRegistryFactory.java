package helloworld.di;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import io.micrometer.core.instrument.MeterRegistry;
import javax.annotation.processing.Generated;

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
public final class MonitoringSecurityModule_ProvideMeterRegistryFactory implements Factory<MeterRegistry> {
  private final MonitoringSecurityModule module;

  public MonitoringSecurityModule_ProvideMeterRegistryFactory(MonitoringSecurityModule module) {
    this.module = module;
  }

  @Override
  public MeterRegistry get() {
    return provideMeterRegistry(module);
  }

  public static MonitoringSecurityModule_ProvideMeterRegistryFactory create(
      MonitoringSecurityModule module) {
    return new MonitoringSecurityModule_ProvideMeterRegistryFactory(module);
  }

  public static MeterRegistry provideMeterRegistry(MonitoringSecurityModule instance) {
    return Preconditions.checkNotNullFromProvides(instance.provideMeterRegistry());
  }
}
