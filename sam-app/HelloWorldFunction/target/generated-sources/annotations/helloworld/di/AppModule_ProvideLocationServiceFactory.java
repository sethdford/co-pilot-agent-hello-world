package helloworld.di;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import helloworld.domain.LocationService;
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
public final class AppModule_ProvideLocationServiceFactory implements Factory<LocationService> {
  private final AppModule module;

  public AppModule_ProvideLocationServiceFactory(AppModule module) {
    this.module = module;
  }

  @Override
  public LocationService get() {
    return provideLocationService(module);
  }

  public static AppModule_ProvideLocationServiceFactory create(AppModule module) {
    return new AppModule_ProvideLocationServiceFactory(module);
  }

  public static LocationService provideLocationService(AppModule instance) {
    return Preconditions.checkNotNullFromProvides(instance.provideLocationService());
  }
}
