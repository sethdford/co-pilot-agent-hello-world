package helloworld.di;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import helloworld.infrastructure.monitoring.SecurityMonitoringAspect;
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
public final class MonitoringSecurityModule_ProvideSecurityAspectFactory implements Factory<SecurityMonitoringAspect> {
  private final MonitoringSecurityModule module;

  public MonitoringSecurityModule_ProvideSecurityAspectFactory(MonitoringSecurityModule module) {
    this.module = module;
  }

  @Override
  public SecurityMonitoringAspect get() {
    return provideSecurityAspect(module);
  }

  public static MonitoringSecurityModule_ProvideSecurityAspectFactory create(
      MonitoringSecurityModule module) {
    return new MonitoringSecurityModule_ProvideSecurityAspectFactory(module);
  }

  public static SecurityMonitoringAspect provideSecurityAspect(MonitoringSecurityModule instance) {
    return Preconditions.checkNotNullFromProvides(instance.provideSecurityAspect());
  }
}
