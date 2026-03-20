package com.idm.claims.infrastructure.client;

import com.idm.claims.application.client.PolicyClient;
import com.idm.claims.domain.exception.ExternalServiceException;
import com.idm.claims.domain.exception.NotFoundException;
import com.idm.claims.infrastructure.client.dto.PolicyDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
@Slf4j
@Component
@RequiredArgsConstructor
public class PolicyWebClient implements PolicyClient {

    private final WebClient policyWebClient;

    @Override
    public Mono<PolicyDto> getPolicyById(Long policyId) {
        return policyWebClient.get()
                .uri("/policies/{id}", policyId)
                .retrieve()
                .onStatus(
                        status -> status.value() == 404,
                        response -> Mono.error(new NotFoundException("Policy not found"))
                )
                .onStatus(
                        HttpStatusCode::is4xxClientError,
                        response -> Mono.error(new ExternalServiceException("Policy service returned client error"))
                )
                .onStatus(
                        HttpStatusCode::is5xxServerError,
                        response -> Mono.error(new ExternalServiceException("Policy service unavailable"))
                )
                .bodyToMono(PolicyDto.class)
                .doOnSuccess(policy -> log.info("Policy retrieved successfully. policyId={}", policyId))
                .doOnError(error -> log.error("Error calling policy service. policyId={}", policyId, error));
    }
}
