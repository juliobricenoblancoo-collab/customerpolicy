package com.idm.customerpolicy.controller;

import com.idm.customerpolicy.service.PolicyService;
import lombok.RequiredArgsConstructor;
import org.openapitools.api.PoliciesApi;
import org.openapitools.model.PolicyRequest;
import org.openapitools.model.PolicyResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;


@RestController
public class PolicyController implements PoliciesApi {

    private final PolicyService service;

    public PolicyController(PolicyService service) {
        this.service = service;
    }

    @Override
    public Mono<ResponseEntity<PolicyResponse>> createPolicy(
            Mono<PolicyRequest> request,
            ServerWebExchange exchange
    ) {
        return request
                .flatMap(service::create)
                .map(response -> ResponseEntity.status(HttpStatus.CREATED).body(response));
    }

    @Override
    public Mono<ResponseEntity<PolicyResponse>> getPolicyById(
            Long id,
            ServerWebExchange exchange
    ) {
        return service.getById(id)
                .map(ResponseEntity::ok);
    }
}
