package com.idm.claims.domain.exception;

import com.idm.claims.generated.model.ErrorDetail;

import java.util.List;

public class RequestValidationException extends RuntimeException {

    private final List<ErrorDetail> details;

    public RequestValidationException(String message, List<ErrorDetail> details) {
        super(message);
        this.details = details;
    }

    public List<ErrorDetail> getDetails() {
        return details;
    }
}
