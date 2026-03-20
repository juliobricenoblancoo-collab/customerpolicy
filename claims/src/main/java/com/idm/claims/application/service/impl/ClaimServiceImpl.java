package com.idm.claims.application.service.impl;

import com.idm.claims.application.client.PolicyClient;
import com.idm.claims.application.service.ClaimService;
import com.idm.claims.domain.exception.BusinessException;
import com.idm.claims.domain.exception.NotFoundException;
import com.idm.claims.domain.model.Claim;
import com.idm.claims.domain.repository.ClaimRepository;
import com.idm.claims.infrastructure.client.dto.PolicyDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.function.Predicate;
import java.util.function.Supplier;

@Service
@RequiredArgsConstructor
public class ClaimServiceImpl implements ClaimService {

    private static final String POLICY_ACTIVE = "ACTIVE";
    private static final String CLAIM_OPEN = "OPEN";

    private final ClaimRepository claimRepository;
    private final PolicyClient policyClient;

    private final Predicate<PolicyDto> isPolicyActive =
            policy -> POLICY_ACTIVE.equalsIgnoreCase(policy.status());

    private final Supplier<BusinessException> duplicateClaimException =
            () -> new BusinessException("Duplicate claim");

    @Override
    public Mono<Claim> create(Long policyId, String type, String description, LocalDate incidentDate) {
        return policyClient.getPolicyById(policyId)
                .switchIfEmpty(Mono.error(new NotFoundException("Policy not found")))
                .flatMap(policy -> {
                    if (!"ACTIVE".equalsIgnoreCase(policy.status())) {
                        return Mono.error(new BusinessException("Policy is not active"));
                    }

                    return claimRepository.existsDuplicate(policyId, type, incidentDate)
                            .flatMap(exists -> exists
                                    ? Mono.error(new BusinessException(
                                    "A claim already exists for policyId=%d, type=%s and incidentDate=%s"
                                            .formatted(policyId, type, incidentDate)
                            ))
                                    : claimRepository.save(buildClaim(policyId, type, description, incidentDate)));
                });
    }

    @Override
    public Mono<Claim> getById(Long id) {
        return claimRepository.findById(id)
                .switchIfEmpty(Mono.error(new NotFoundException("Claim not found")));
    }

    @Override
    public Flux<Claim> getByPolicyId(Long policyId) {
        return claimRepository.findByPolicyId(policyId);
    }

    private Claim buildClaim(Long policyId, String type, String description, LocalDate incidentDate) {
        return new Claim(
                null,
                policyId,
                type,
                description,
                incidentDate,
                CLAIM_OPEN,
                LocalDateTime.now()
        );
    }
}
