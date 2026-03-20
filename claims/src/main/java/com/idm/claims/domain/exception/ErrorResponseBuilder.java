package com.idm.claims.domain.exception;

import com.idm.claims.generated.model.ErrorResponse;
import org.springframework.stereotype.Component;

@Component
public class ErrorResponseBuilder {

    public ErrorResponse build(String code, String message) {
        ErrorResponse error = new ErrorResponse();
        error.setCode(code);
        error.setMessage(message);
        error.setDetails(java.util.List.of());
        return error;
    }
}
