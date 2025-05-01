package helloworld.domain;

import java.io.IOException;
import java.util.Optional;

public interface LocationService {
    Optional<String> getCurrentLocation() throws IOException;
}