package com.idm.customerpolicy.controller;

import com.idm.customerpolicy.service.CustomerService;
import com.idm.customerpolicy.service.PolicyService;
import lombok.RequiredArgsConstructor;
import org.openapitools.api.CustomersApi;
import org.openapitools.model.CustomerRequest;
import org.openapitools.model.CustomerResponse;
import org.openapitools.model.PolicyResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
public class CustomerController implements CustomersApi {

    private final CustomerService service;
    private final PolicyService policyService;

    public CustomerController(CustomerService service, PolicyService policyService) {
        this.service = service;
        this.policyService = policyService;
    }

    @Override
    public Mono<ResponseEntity<CustomerResponse>> createCustomer(
            Mono<CustomerRequest> request,
            ServerWebExchange exchange
    ) {
        return request
                .flatMap(service::create)
                .map(response -> ResponseEntity.status(201).body(response));
    }

    @Override
    public Mono<ResponseEntity<CustomerResponse>> getCustomerById(
            Long id,
            ServerWebExchange exchange
    ) {
        return service.getById(id)
                .map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<Flux<PolicyResponse>>> getPoliciesByCustomer(
            Long customerId,
            ServerWebExchange exchange
    ) {
        return Mono.just(ResponseEntity.ok(policyService.getByCustomer(customerId)));
    }
}