package com.idm.claims.domain.exception;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.idm.claims.generated.model.ErrorResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebExceptionHandler;
import reactor.core.publisher.Mono;

@Component
@Order(-2)
@RequiredArgsConstructor
public class GlobalExceptionHandler implements WebExceptionHandler {

    private final ObjectMapper objectMapper;

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        if (exchange.getResponse().isCommitted()) {
            return Mono.error(ex);
        }

        HttpStatus status;
        ErrorResponse response = new ErrorResponse();

        if (ex instanceof RequestValidationException validationException) {
            status = HttpStatus.BAD_REQUEST;
            response.setCode("BAD_REQUEST");
            response.setMessage(validationException.getMessage());
            response.setDetails(validationException.getDetails());
        } else if (ex instanceof BadRequestException) {
            status = HttpStatus.BAD_REQUEST;
            response.setCode("BAD_REQUEST");
            response.setMessage(ex.getMessage());
            response.setDetails(java.util.List.of());
        } else if (ex instanceof NotFoundException) {
            status = HttpStatus.NOT_FOUND;
            response.setCode("NOT_FOUND");
            response.setMessage(ex.getMessage());
            response.setDetails(java.util.List.of());
        } else if (ex instanceof BusinessException) {
            status = HttpStatus.CONFLICT;
            response.setCode("BUSINESS_ERROR");
            response.setMessage(ex.getMessage());
            response.setDetails(java.util.List.of());
        } else if (ex instanceof ExternalServiceException) {
            status = HttpStatus.BAD_GATEWAY;
            response.setCode("EXTERNAL_SERVICE_ERROR");
            response.setMessage(ex.getMessage());
            response.setDetails(java.util.List.of());
        } else {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
            response.setCode("INTERNAL_SERVER_ERROR");
            response.setMessage("Unexpected error");
            response.setDetails(java.util.List.of());
        }

        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);

        try {
            byte[] bytes = objectMapper.writeValueAsBytes(response);
            return exchange.getResponse()
                    .writeWith(Mono.just(exchange.getResponse().bufferFactory().wrap(bytes)));
        } catch (Exception jsonEx) {
            return Mono.error(jsonEx);
        }
    }
}
