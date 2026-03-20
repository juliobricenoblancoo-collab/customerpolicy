package com.idm.claims.application.service;

import com.idm.claims.domain.model.Claim;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


public interface ClaimService {
    Mono<Claim> create(Long policyId, String type, String description, java.time.LocalDate incidentDate);
    Mono<Claim> getById(Long id);
    Flux<Claim> getByPolicyId(Long policyId);
}
