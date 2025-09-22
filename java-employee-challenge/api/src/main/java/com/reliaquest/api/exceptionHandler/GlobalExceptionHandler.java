package com.reliaquest.api.exceptionHandler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reliaquest.api.model.wrapper.ApiErrorResponse;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(EmployeeNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleEmployeeNotFound(EmployeeNotFoundException ex) {
        ApiErrorResponse error = new ApiErrorResponse(HttpStatus.NOT_FOUND.value(), ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(HttpClientErrorException.NotFound.class)
    public ResponseEntity<ApiErrorResponse> handleNotFound(HttpClientErrorException ex) {
        ApiErrorResponse error = new ApiErrorResponse(
                HttpStatus.NOT_FOUND.value(), "External API returned Not Found: " + ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(HttpServerErrorException.class)
    public ResponseEntity<ApiErrorResponse> handleHttpServerErrorException(HttpServerErrorException ex) {
        logger.error("An external API returned a 5xx server error: {}", ex.getMessage());

        // Attempting to parse the response body
        String responseBody = ex.getResponseBodyAsString();
        try {
            // Create a map to parse the JSON response.
            Map<String, Object> errorMap = new ObjectMapper().readValue(responseBody, Map.class);
            String externalErrorMessage = (String) errorMap.get("error");

            // Extract the shorter message from the error string.
            String userFriendlyMessage = "External service validation failed.";
            int startIndex = externalErrorMessage.lastIndexOf("default message [");
            if (startIndex != -1) {
                int endIndex = externalErrorMessage.lastIndexOf("]]");
                if (endIndex != -1) {
                    userFriendlyMessage =
                            externalErrorMessage.substring(startIndex + "default message [".length(), endIndex);
                }
            }

            // Return a 400 Bad Request with the validation error message.
            ApiErrorResponse errorResponse = new ApiErrorResponse(HttpStatus.BAD_REQUEST.value(), userFriendlyMessage);
            return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);

        } catch (Exception parseException) {
            // This fallback to a generic 502 Bad Gateway error if the response body is not valid JSON.
            logger.error("Failed to parse external API error response: {}", parseException.getMessage());
            ApiErrorResponse errorResponse = new ApiErrorResponse(
                    HttpStatus.BAD_GATEWAY.value(),
                    "External service is currently unavailable or misconfigured. Please try again later.");
            return new ResponseEntity<>(errorResponse, HttpStatus.BAD_GATEWAY);
        }
    }
}
