package com.idm.claims.infrastructure.persistence.repository;

import com.idm.claims.infrastructure.persistence.entity.ClaimEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.time.LocalDate;


public interface SpringDataClaimRepository extends ReactiveCrudRepository<ClaimEntity, Long> {
    Flux<ClaimEntity> findByPolicyId(Long policyId);
    Mono<Boolean> existsByPolicyIdAndTypeAndIncidentDate(Long policyId, String type, LocalDate incidentDate);
}
