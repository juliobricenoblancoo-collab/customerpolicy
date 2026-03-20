package com.idm.customerpolicy.service.impl;

import com.idm.customerpolicy.entity.PolicyEntity;
import com.idm.customerpolicy.exception.BusinessException;
import com.idm.customerpolicy.exception.NotFoundException;
import com.idm.customerpolicy.repository.CustomerRepository;
import com.idm.customerpolicy.repository.PolicyRepository;
import com.idm.customerpolicy.service.PolicyService;
import lombok.RequiredArgsConstructor;
import org.openapitools.model.CoverageType;
import org.openapitools.model.PolicyRequest;
import org.openapitools.model.PolicyResponse;
import org.openapitools.model.PolicyStatus;
import org.openapitools.model.PolicyType;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.function.Function;

@Service
public class PolicyServiceImpl implements PolicyService {

    private final PolicyRepository policyRepository;
    private final CustomerRepository customerRepository;

    public PolicyServiceImpl(PolicyRepository policyRepository, CustomerRepository customerRepository) {
        this.policyRepository = policyRepository;
        this.customerRepository = customerRepository;
    }

    private final Function<PolicyRequest, Double> premiumCalculator = request -> {
        double base = switch (request.getType()) {
            case VEHICLE -> 100d;
            case HEALTH -> 150d;
            case LIFE -> 80d;
        };

        return request.getCoverage() == CoverageType.FULL ? base * 1.5 : base;
    };

    @Override
    public Mono<PolicyResponse> create(PolicyRequest request) {
        return customerRepository.findById(request.getCustomerId())
                .switchIfEmpty(Mono.error(new NotFoundException("Customer not found")))
                .flatMap(customer -> validateBusinessRules(request)
                        .then(savePolicy(request)))
                .map(this::toResponse);
    }

    @Override
    public Mono<PolicyResponse> getById(Long id) {
        return policyRepository.findById(id)
                .switchIfEmpty(Mono.error(new NotFoundException("Policy not found")))
                .map(this::toResponse);
    }

    @Override
    public Flux<PolicyResponse> getByCustomer(Long customerId) {
        return policyRepository.findByCustomerId(customerId)
                .map(this::toResponse);
    }

    private Mono<Void> validateBusinessRules(PolicyRequest request) {
        return policyRepository.findByCustomerId(request.getCustomerId())
                .filter(policy ->
                        policy.type().equals(request.getType().name()) &&
                                policy.coverage().equals(request.getCoverage().name()) &&
                                PolicyStatus.ACTIVE.name().equals(policy.status())
                )
                .next()
                .flatMap(existing -> Mono.<Void>error(
                        new BusinessException("An active policy with the same type and coverage already exists for this customer")
                ))
                .switchIfEmpty(Mono.empty());
    }

    private Mono<PolicyEntity> savePolicy(PolicyRequest request) {
        PolicyEntity entity = new PolicyEntity(
                null,
                request.getCustomerId(),
                request.getType().name(),
                request.getCoverage().name(),
                premiumCalculator.apply(request),
                PolicyStatus.ACTIVE.name()
        );

        return policyRepository.save(entity);
    }

    private PolicyResponse toResponse(PolicyEntity entity) {
        return new PolicyResponse()
                .id(entity.id())
                .customerId(entity.customerId())
                .type(PolicyType.fromValue(entity.type()))
                .coverage(CoverageType.fromValue(entity.coverage()))
                .premium(entity.premium())
                .status(PolicyStatus.fromValue(entity.status()));
    }
}