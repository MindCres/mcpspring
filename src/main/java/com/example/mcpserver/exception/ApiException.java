package com.example.mcpserver.exception;

/**
 * Custom exception for API-related errors.
 */
public class ApiException extends RuntimeException {

    private final int statusCode;
    private final String apiName;

    public ApiException(String message, String apiName, int statusCode) {
        super(message);
        this.apiName = apiName;
        this.statusCode = statusCode;
    }

    public ApiException(String message, String apiName, Throwable cause) {
        super(message, cause);
        this.apiName = apiName;
        this.statusCode = 500;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getApiName() {
        return apiName;
    }

    @Override
    public String toString() {
        return String.format("ApiException[api=%s, status=%d]: %s", apiName, statusCode, getMessage());
    }
}
