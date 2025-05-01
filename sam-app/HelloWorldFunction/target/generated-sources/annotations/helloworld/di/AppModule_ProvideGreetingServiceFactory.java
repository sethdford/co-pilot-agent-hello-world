package helloworld.di;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import helloworld.application.GreetingService;
import helloworld.domain.LocationService;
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
public final class AppModule_ProvideGreetingServiceFactory implements Factory<GreetingService> {
  private final AppModule module;

  private final Provider<LocationService> locationServiceProvider;

  public AppModule_ProvideGreetingServiceFactory(AppModule module,
      Provider<LocationService> locationServiceProvider) {
    this.module = module;
    this.locationServiceProvider = locationServiceProvider;
  }

  @Override
  public GreetingService get() {
    return provideGreetingService(module, locationServiceProvider.get());
  }

  public static AppModule_ProvideGreetingServiceFactory create(AppModule module,
      Provider<LocationService> locationServiceProvider) {
    return new AppModule_ProvideGreetingServiceFactory(module, locationServiceProvider);
  }

  public static GreetingService provideGreetingService(AppModule instance,
      LocationService locationService) {
    return Preconditions.checkNotNullFromProvides(instance.provideGreetingService(locationService));
  }
}
