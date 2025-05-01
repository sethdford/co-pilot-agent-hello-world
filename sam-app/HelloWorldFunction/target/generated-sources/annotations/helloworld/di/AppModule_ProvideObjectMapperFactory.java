package helloworld.di;

import com.fasterxml.jackson.databind.ObjectMapper;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class AppModule_ProvideObjectMapperFactory implements Factory<ObjectMapper> {
  private final AppModule module;

  public AppModule_ProvideObjectMapperFactory(AppModule module) {
    this.module = module;
  }

  @Override
  public ObjectMapper get() {
    return provideObjectMapper(module);
  }

  public static AppModule_ProvideObjectMapperFactory create(AppModule module) {
    return new AppModule_ProvideObjectMapperFactory(module);
  }

  public static ObjectMapper provideObjectMapper(AppModule instance) {
    return Preconditions.checkNotNullFromProvides(instance.provideObjectMapper());
  }
}
