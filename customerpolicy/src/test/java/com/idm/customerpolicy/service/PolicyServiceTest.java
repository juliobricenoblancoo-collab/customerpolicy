package com.idm.customerpolicy.service;

import com.idm.customerpolicy.entity.CustomerEntity;
import com.idm.customerpolicy.entity.PolicyEntity;
import com.idm.customerpolicy.exception.BusinessException;
import com.idm.customerpolicy.exception.NotFoundException;
import com.idm.customerpolicy.repository.CustomerRepository;
import com.idm.customerpolicy.repository.PolicyRepository;
import com.idm.customerpolicy.service.impl.PolicyServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openapitools.model.CoverageType;
import org.openapitools.model.PolicyRequest;
import org.openapitools.model.PolicyStatus;
import org.openapitools.model.PolicyType;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class PolicyServiceTest {

    @Mock
    private PolicyRepository policyRepository;

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private PolicyServiceImpl service;

    @Test
    void shouldCreatePolicySuccessfully() {
        PolicyRequest request = new PolicyRequest()
                .customerId(1L)
                .type(PolicyType.VEHICLE)
                .coverage(CoverageType.FULL);

        CustomerEntity customer = new CustomerEntity(1L, "Erick", "123", "mail");

        PolicyEntity saved = new PolicyEntity(
                1L,
                1L,
                "VEHICLE",
                "FULL",
                150.0,
                PolicyStatus.ACTIVE.name()
        );

        when(customerRepository.findById(1L))
                .thenReturn(Mono.just(customer));

        when(policyRepository.findByCustomerId(1L))
                .thenReturn(Flux.empty());

        when(policyRepository.save(any()))
                .thenReturn(Mono.just(saved));

        StepVerifier.create(service.create(request))
                .expectNextMatches(response ->
                        response.getId().equals(1L) &&
                                response.getPremium().equals(150.0) &&
                                response.getStatus().name().equals("ACTIVE")
                )
                .verifyComplete();
    }

    @Test
    void shouldReturnPolicyById() {
        PolicyEntity entity = new PolicyEntity(
                1L,
                1L,
                "VEHICLE",
                "FULL",
                150.0,
                PolicyStatus.ACTIVE.name()
        );

        when(policyRepository.findById(1L))
                .thenReturn(Mono.just(entity));

        StepVerifier.create(service.getById(1L))
                .expectNextMatches(response ->
                        response.getId().equals(1L) &&
                                response.getType().name().equals("VEHICLE")
                )
                .verifyComplete();
    }

    @Test
    void shouldThrowNotFoundWhenPolicyDoesNotExist() {
        when(policyRepository.findById(1L))
                .thenReturn(Mono.empty());

        StepVerifier.create(service.getById(1L))
                .expectError(NotFoundException.class)
                .verify();
    }

    @Test
    void shouldReturnPoliciesByCustomer() {
        PolicyEntity p1 = new PolicyEntity(1L, 1L, "VEHICLE", "FULL", 150.0, "ACTIVE");
        PolicyEntity p2 = new PolicyEntity(2L, 1L, "HEALTH", "BASIC", 150.0, "ACTIVE");

        when(policyRepository.findByCustomerId(1L))
                .thenReturn(Flux.just(p1, p2));

        StepVerifier.create(service.getByCustomer(1L))
                .expectNextCount(2)
                .verifyComplete();
    }
}