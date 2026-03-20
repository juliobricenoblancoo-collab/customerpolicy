package com.idm.claims.application.client;

import com.idm.claims.infrastructure.client.dto.PolicyDto;
import reactor.core.publisher.Mono;

public interface PolicyClient {
    Mono<PolicyDto> getPolicyById(Long policyId);
}
