package com.idm.customerpolicy.service;

import org.openapitools.model.PolicyRequest;
import org.openapitools.model.PolicyResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface PolicyService {

    Mono<PolicyResponse> create(PolicyRequest request);

    Mono<PolicyResponse> getById(Long id);

    Flux<PolicyResponse> getByCustomer(Long customerId);
}