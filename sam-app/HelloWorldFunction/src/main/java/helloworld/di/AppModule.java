package helloworld.di;

import com.fasterxml.jackson.databind.ObjectMapper;
import dagger.Module;
import dagger.Provides;
import helloworld.domain.LocationService;
import helloworld.domain.LocationServiceImpl;
import helloworld.application.GreetingService;
import javax.inject.Singleton;

@Module
public class AppModule {
    @Provides
    @Singleton
    ObjectMapper provideObjectMapper() {
        return new ObjectMapper();
    }

    @Provides
    @Singleton
    LocationService provideLocationService() {
        return new LocationServiceImpl();
    }

    @Provides
    @Singleton
    GreetingService provideGreetingService(LocationService locationService) {
        return new GreetingService(locationService);
    }
}