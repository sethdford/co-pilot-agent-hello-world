package helloworld.domain;

import software.amazon.lambda.powertools.tracing.Tracing;
import software.amazon.lambda.powertools.tracing.TracingUtils;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.io.IOException;
import java.util.Optional;

@Singleton
public class LocationProvider {
    private final LocationService locationService;

    @Inject
    public LocationProvider(LocationService locationService) {
        this.locationService = locationService;
    }

    @Tracing(segmentName = "LocationLookup")
    public Optional<String> getCurrentLocation() throws IOException {
        try {
            TracingUtils.putAnnotation("service", "location_service");
            TracingUtils.putMetadata("attempt", 1);
            return locationService.getCurrentLocation();
        } catch (IOException e) {
            TracingUtils.putAnnotation("error", true);
            TracingUtils.putMetadata("errorType", e.getClass().getSimpleName());
            TracingUtils.putMetadata("errorMessage", e.getMessage());
            throw e;
        }
    }
}