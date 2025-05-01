package helloworld.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import helloworld.domain.LocationProvider;
import helloworld.exception.BusinessException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import software.amazon.lambda.powertools.metrics.Metrics;


import javax.inject.Inject;
import javax.inject.Singleton;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Singleton
public class GreetingService {
    private static final Logger logger = LogManager.getLogger(GreetingService.class);
    private final LocationProvider locationProvider;

    @Inject
    public GreetingService(LocationProvider locationProvider) {
        this.locationProvider = locationProvider;
    }

    @Metrics(namespace = "HelloWorld")
    public Map<String, String> createGreeting() {
        try {
            Optional<String> locationOpt = locationProvider.getCurrentLocation();
            Metrics.addMetric("LocationLookupSuccess", 1.0);
            Map<String, String> response = new HashMap<>();
            response.put("message", "hello world");
            response.put("location", locationOpt.orElse("unknown"));
            return response;
        } catch (IOException e) {
            logger.error("Error retrieving location", e);
            Metrics.addMetric("LocationLookupFailure", 1.0);
            throw new BusinessException("Error retrieving location information");
        }
    }
}