package com.smartresume.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class ErrorResponseBuilder {

    public static Map<String, Object> buildErrorResponse(String message, int statusCode) {
        Map<String, Object> response = new HashMap<>();
        response.put("error", message);
        response.put("status", statusCode);
        response.put("timestamp", System.currentTimeMillis());
        return response;
    }

    public static Map<String, Object> buildSuccessResponse(Object data, String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("data", data);
        response.put("message", message);
        response.put("status", 200);
        response.put("timestamp", System.currentTimeMillis());
        return response;
    }
}
