package com.reliaquest.api.model.wrapper;

import java.util.Map;

public class ApiValidationErrorResponse extends ApiErrorResponse {

    private Map<String, String> errors;

    public ApiValidationErrorResponse(int status, String message, Map<String, String> errors) {
        super(status, message);
        this.errors = errors;
    }

    public Map<String, String> getErrors() {
        return errors;
    }

    public void setErrors(Map<String, String> errors) {
        this.errors = errors;
    }
}
