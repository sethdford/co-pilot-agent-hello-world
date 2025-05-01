package helloworld.application;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import helloworld.domain.LocationProvider;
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
public final class GreetingService_Factory implements Factory<GreetingService> {
  private final Provider<LocationProvider> locationProvider;

  public GreetingService_Factory(Provider<LocationProvider> locationProvider) {
    this.locationProvider = locationProvider;
  }

  @Override
  public GreetingService get() {
    return newInstance(locationProvider.get());
  }

  public static GreetingService_Factory create(Provider<LocationProvider> locationProvider) {
    return new GreetingService_Factory(locationProvider);
  }

  public static GreetingService newInstance(LocationProvider locationProvider) {
    return new GreetingService(locationProvider);
  }
}
