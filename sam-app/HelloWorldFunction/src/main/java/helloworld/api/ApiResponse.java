package helloworld.api;

import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import helloworld.exception.BusinessException;

import java.util.HashMap;
import java.util.Map;

public class ApiResponse {
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static APIGatewayProxyResponseEvent success(Object body) {
        try {
            Map<String, String> headers = new HashMap<>();
            headers.put("Content-Type", "application/json");
            
            return new APIGatewayProxyResponseEvent()
                .withStatusCode(200)
                .withHeaders(headers)
                .withBody(objectMapper.writeValueAsString(body));
        } catch (JsonProcessingException e) {
            return error(new BusinessException("Error processing response"));
        }
    }

    public static APIGatewayProxyResponseEvent error(Exception e) {
        return ErrorResponse.of(e);
    }
}