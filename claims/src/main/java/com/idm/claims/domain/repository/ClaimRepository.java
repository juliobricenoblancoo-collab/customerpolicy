package com.idm.claims.domain.repository;

import com.idm.claims.domain.model.Claim;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;

public interface ClaimRepository {
    Mono<Claim> save(Claim claim);
    Mono<Claim> findById(Long id);
    Flux<Claim> findByPolicyId(Long policyId);
    Mono<Boolean> existsDuplicate(Long policyId, String type, LocalDate incidentDate);
}
