package helloworld.domain;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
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
public final class LocationServiceImpl_Factory implements Factory<LocationServiceImpl> {
  @Override
  public LocationServiceImpl get() {
    return newInstance();
  }

  public static LocationServiceImpl_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static LocationServiceImpl newInstance() {
    return new LocationServiceImpl();
  }

  private static final class InstanceHolder {
    private static final LocationServiceImpl_Factory INSTANCE = new LocationServiceImpl_Factory();
  }
}
