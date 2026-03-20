package com.idm.customerpolicy.repository;

import com.idm.customerpolicy.entity.PolicyEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

public interface PolicyRepository extends ReactiveCrudRepository<PolicyEntity, Long> {

    Flux<PolicyEntity> findByCustomerId(Long customerId);
}