package com.idm.customerpolicy.service;

import org.openapitools.model.CustomerRequest;
import org.openapitools.model.CustomerResponse;
import reactor.core.publisher.Mono;

public interface CustomerService {

    Mono<CustomerResponse> create(CustomerRequest request);

    Mono<CustomerResponse> getById(Long id);
}