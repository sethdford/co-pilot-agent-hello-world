package helloworld.infrastructure.monitoring;

import io.micrometer.cloudwatch2.CloudWatchConfig;
import io.micrometer.cloudwatch2.CloudWatchMeterRegistry;
import io.micrometer.core.instrument.Clock;
import io.micrometer.core.instrument.MeterRegistry;
import software.amazon.awssdk.services.cloudwatch.CloudWatchAsyncClient;

import javax.inject.Singleton;
import java.time.Duration;
import java.util.Map;

@Singleton

@Singleton
public class MetricsConfig {

    @Singleton
    public MeterRegistry meterRegistry() {
        CloudWatchConfig cloudWatchConfig = new CloudWatchConfig() {
            private final Map<String, String> configuration = Map.of(
                "cloudwatch.namespace", "HelloWorldFunction",
                "cloudwatch.step", Duration.ofMinutes(1).toString()
            );

            @Override
            public String get(String key) {
                return configuration.get(key);
            }
        };

        return new CloudWatchMeterRegistry(
            cloudWatchConfig,
            Clock.SYSTEM,
            CloudWatchAsyncClient.builder().build()
        );
    }
}