package com.idm.claims.api.handler;

import com.idm.claims.api.mapper.ClaimApiMapper;
import com.idm.claims.application.service.ClaimService;
import com.idm.claims.domain.exception.BadRequestException;
import com.idm.claims.domain.exception.RequestValidationException;
import com.idm.claims.generated.model.ClaimRequest;
import com.idm.claims.generated.model.ErrorDetail;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.core.codec.DecodingException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class ClaimHandler {

    private final ClaimService claimService;
    private final ClaimApiMapper mapper;
    private final Validator validator;

    public Mono<ServerResponse> createClaim(ServerRequest request) {
        return request.bodyToMono(ClaimRequest.class)
                .switchIfEmpty(Mono.error(new BadRequestException("Request body is required")))
                .onErrorMap(DecodingException.class, ex -> new BadRequestException("Malformed JSON request"))
                .flatMap(this::validateRequest)
                .flatMap(body -> claimService.create(
                        mapper.policyId(body),
                        mapper.type(body),
                        mapper.description(body),
                        mapper.incidentDate(body)
                ))
                .map(mapper::toResponse)
                .flatMap(response -> ServerResponse.status(HttpStatus.CREATED)
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(response));
    }

    public Mono<ServerResponse> getClaimById(ServerRequest request) {
        Long id;
        try {
            id = Long.valueOf(request.pathVariable("id"));
        } catch (NumberFormatException ex) {
            return Mono.error(new BadRequestException("Claim id must be a valid number"));
        }

        if (id < 1) {
            return Mono.error(new BadRequestException("Claim id must be greater than or equal to 1"));
        }

        return claimService.getById(id)
                .map(mapper::toResponse)
                .flatMap(response -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(response));
    }

    public Mono<ServerResponse> getClaimsByPolicyId(ServerRequest request) {
        Long policyId;
        try {
            policyId = Long.valueOf(request.pathVariable("policyId"));
        } catch (NumberFormatException ex) {
            return Mono.error(new BadRequestException("Policy id must be a valid number"));
        }

        if (policyId < 1) {
            return Mono.error(new BadRequestException("Policy id must be greater than or equal to 1"));
        }

        return ServerResponse.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(claimService.getByPolicyId(policyId).map(mapper::toResponse), Object.class);
    }

    private Mono<ClaimRequest> validateRequest(ClaimRequest request) {
        Set<ConstraintViolation<ClaimRequest>> violations = validator.validate(request);

        if (violations.isEmpty()) {
            return Mono.just(request);
        }

        List<ErrorDetail> details = violations.stream()
                .map(this::toErrorDetail)
                .toList();

        return Mono.error(new RequestValidationException("Validation failed", details));
    }

    private ErrorDetail toErrorDetail(ConstraintViolation<ClaimRequest> violation) {
        ErrorDetail detail = new ErrorDetail();
        detail.setField(violation.getPropertyPath().toString());
        detail.setMessage(violation.getMessage());
        return detail;
    }
}
