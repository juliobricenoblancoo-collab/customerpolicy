package com.idm.claims.service;

import com.idm.claims.application.client.PolicyClient;
import com.idm.claims.application.service.impl.ClaimServiceImpl;
import com.idm.claims.domain.exception.BusinessException;
import com.idm.claims.domain.exception.NotFoundException;
import com.idm.claims.domain.model.Claim;
import com.idm.claims.domain.repository.ClaimRepository;
import com.idm.claims.infrastructure.client.dto.PolicyDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClaimServiceImplTest {

    @Mock
    private ClaimRepository claimRepository;

    @Mock
    private PolicyClient policyClient;

    @InjectMocks
    private ClaimServiceImpl claimService;

    private Claim claim;
    private PolicyDto activePolicy;
    private PolicyDto inactivePolicy;

    @BeforeEach
    void setUp() {
        claim = new Claim(
                1L,
                1L,
                "ACCIDENT",
                "Minor crash",
                LocalDate.of(2026, 3, 20),
                "OPEN",
                LocalDateTime.now()
        );

        activePolicy = new PolicyDto(
                1L,
                1L,
                "VEHICLE",
                "FULL",
                100.0,
                "ACTIVE"
        );

        inactivePolicy = new PolicyDto(
                1L,
                1L,
                "VEHICLE",
                "FULL",
                100.0,
                "INACTIVE"
        );
    }

    @Test
    void shouldCreateClaimWhenPolicyExistsAndIsActive() {
        when(policyClient.getPolicyById(1L)).thenReturn(Mono.just(activePolicy));
        when(claimRepository.existsDuplicate(1L, "ACCIDENT", LocalDate.of(2026, 3, 20)))
                .thenReturn(Mono.just(false));
        when(claimRepository.save(ArgumentMatchers.any(Claim.class)))
                .thenReturn(Mono.just(claim));

        StepVerifier.create(
                        claimService.create(1L, "ACCIDENT", "Minor crash", LocalDate.of(2026, 3, 20))
                )
                .expectNextMatches(saved ->
                        saved.policyId().equals(1L)
                                && saved.type().equals("ACCIDENT")
                                && saved.status().equals("OPEN")
                )
                .verifyComplete();
    }

    @Test
    void shouldThrowNotFoundWhenPolicyDoesNotExist() {
        when(policyClient.getPolicyById(1L))
                .thenReturn(Mono.empty());

        StepVerifier.create(
                        claimService.create(1L, "ACCIDENT", "Minor crash", LocalDate.of(2026, 3, 20))
                )
                .expectErrorMatches(error ->
                        error instanceof NotFoundException
                                && error.getMessage().equals("Policy not found")
                )
                .verify();
    }

    @Test
    void shouldThrowBusinessExceptionWhenPolicyIsInactive() {
        when(policyClient.getPolicyById(1L))
                .thenReturn(Mono.just(inactivePolicy));

        StepVerifier.create(
                        claimService.create(1L, "ACCIDENT", "Minor crash", LocalDate.of(2026, 3, 20))
                )
                .expectErrorMatches(error ->
                        error instanceof BusinessException
                                && error.getMessage().equals("Policy is not active")
                )
                .verify();
    }

    @Test
    void shouldThrowBusinessExceptionWhenClaimIsDuplicate() {
        when(policyClient.getPolicyById(1L)).thenReturn(Mono.just(activePolicy));
        when(claimRepository.existsDuplicate(1L, "ACCIDENT", LocalDate.of(2026, 3, 20)))
                .thenReturn(Mono.just(true));

        StepVerifier.create(
                        claimService.create(1L, "ACCIDENT", "Minor crash", LocalDate.of(2026, 3, 20))
                )
                .expectErrorMatches(error ->
                        error instanceof BusinessException
                                && error.getMessage().contains("A claim already exists")
                )
                .verify();
    }

    @Test
    void shouldGetClaimById() {
        when(claimRepository.findById(1L)).thenReturn(Mono.just(claim));

        StepVerifier.create(claimService.getById(1L))
                .expectNext(claim)
                .verifyComplete();
    }

    @Test
    void shouldThrowNotFoundWhenClaimDoesNotExist() {
        when(claimRepository.findById(1L)).thenReturn(Mono.empty());

        StepVerifier.create(claimService.getById(1L))
                .expectErrorMatches(error ->
                        error instanceof NotFoundException
                                && error.getMessage().equals("Claim not found")
                )
                .verify();
    }

    @Test
    void shouldReturnClaimsByPolicyId() {
        when(claimRepository.findByPolicyId(1L)).thenReturn(Flux.just(claim));

        StepVerifier.create(claimService.getByPolicyId(1L))
                .expectNext(claim)
                .verifyComplete();
    }
}
