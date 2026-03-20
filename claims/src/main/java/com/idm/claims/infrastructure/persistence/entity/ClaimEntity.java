package com.idm.claims.infrastructure.persistence.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Table("claims")
public record ClaimEntity(
        @Id Long id,
        Long policyId,
        String type,
        String description,
        LocalDate incidentDate,
        String status,
        LocalDateTime createdAt
) {}
