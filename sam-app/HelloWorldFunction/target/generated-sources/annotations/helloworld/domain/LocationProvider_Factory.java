package helloworld.domain;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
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
public final class LocationProvider_Factory implements Factory<LocationProvider> {
  private final Provider<LocationService> locationServiceProvider;

  public LocationProvider_Factory(Provider<LocationService> locationServiceProvider) {
    this.locationServiceProvider = locationServiceProvider;
  }

  @Override
  public LocationProvider get() {
    return newInstance(locationServiceProvider.get());
  }

  public static LocationProvider_Factory create(Provider<LocationService> locationServiceProvider) {
    return new LocationProvider_Factory(locationServiceProvider);
  }

  public static LocationProvider newInstance(LocationService locationService) {
    return new LocationProvider(locationService);
  }
}
