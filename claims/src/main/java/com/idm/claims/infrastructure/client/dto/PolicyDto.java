package com.idm.claims.infrastructure.client.dto;

public record PolicyDto(
        Long id,
        Long customerId,
        String type,
        String coverage,
        Double premium,
        String status
) {
}
