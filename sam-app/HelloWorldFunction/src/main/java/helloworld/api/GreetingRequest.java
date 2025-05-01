package helloworld.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class GreetingRequest {
    @NotBlank(message = "Name is required")
    @Pattern(regexp = "^[a-zA-Z0-9\\s]{1,100}$", message = "Name must be alphanumeric and less than 100 characters")
    private String name;

    @Pattern(regexp = "^[a-z]{2}(-[A-Z]{2})?$", message = "Invalid locale format. Use format: 'en' or 'en-US'")
    private String locale;
}