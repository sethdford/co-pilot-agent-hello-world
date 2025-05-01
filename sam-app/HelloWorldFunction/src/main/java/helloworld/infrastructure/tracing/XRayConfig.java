package helloworld.infrastructure.tracing;

import com.amazonaws.xray.AWSXRay;
import com.amazonaws.xray.AWSXRayRecorderBuilder;
import com.amazonaws.xray.plugins.EC2Plugin;
import com.amazonaws.xray.plugins.ECSPlugin;
import com.amazonaws.xray.strategy.sampling.DefaultSamplingStrategy;

import javax.annotation.PostConstruct;
import javax.inject.Singleton;

@Singleton
public class XRayConfig {
    
    @PostConstruct
    public void init() {
        AWSXRayRecorderBuilder builder = AWSXRayRecorderBuilder.standard()
            .withSamplingStrategy(new DefaultSamplingStrategy())
            .withPlugin(new EC2Plugin())
            .withPlugin(new ECSPlugin());

        AWSXRay.setGlobalRecorder(builder.build());
    }
}