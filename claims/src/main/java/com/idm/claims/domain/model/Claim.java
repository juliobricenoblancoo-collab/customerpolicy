package com.idm.claims.domain.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record Claim(
        Long id,
        Long policyId,
        String type,
        String description,
        LocalDate incidentDate,
        String status,
        LocalDateTime createdAt
) {}
