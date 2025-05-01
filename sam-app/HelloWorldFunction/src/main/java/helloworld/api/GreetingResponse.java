package helloworld.api;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class GreetingResponse {
    private String message;
    private String location;
    private String locale;
}