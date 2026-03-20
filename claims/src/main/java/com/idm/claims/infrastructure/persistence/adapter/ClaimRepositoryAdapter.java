package com.idm.claims.infrastructure.persistence.adapter;

import com.idm.claims.domain.model.Claim;
import com.idm.claims.domain.repository.ClaimRepository;
import com.idm.claims.infrastructure.persistence.entity.ClaimEntity;
import com.idm.claims.infrastructure.persistence.repository.SpringDataClaimRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;

@Repository
@RequiredArgsConstructor
public class ClaimRepositoryAdapter implements ClaimRepository {

    private final SpringDataClaimRepository repository;

    @Override
    public Mono<Claim> save(Claim claim) {
        return repository.save(toEntity(claim))
                .map(this::toDomain);
    }

    @Override
    public Mono<Claim> findById(Long id) {
        return repository.findById(id)
                .map(this::toDomain);
    }

    @Override
    public Flux<Claim> findByPolicyId(Long policyId) {
        return repository.findByPolicyId(policyId)
                .map(this::toDomain);
    }

    @Override
    public Mono<Boolean> existsDuplicate(Long policyId, String type, LocalDate incidentDate) {
        return repository.existsByPolicyIdAndTypeAndIncidentDate(policyId, type, incidentDate);
    }

    private ClaimEntity toEntity(Claim claim) {
        return new ClaimEntity(
                claim.id(),
                claim.policyId(),
                claim.type(),
                claim.description(),
                claim.incidentDate(),
                claim.status(),
                claim.createdAt()
        );
    }

    private Claim toDomain(ClaimEntity entity) {
        return new Claim(
                entity.id(),
                entity.policyId(),
                entity.type(),
                entity.description(),
                entity.incidentDate(),
                entity.status(),
                entity.createdAt()
        );
    }
}
