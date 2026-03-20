package com.idm.customerpolicy.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("policies")
public record PolicyEntity(
        @Id Long id,
        Long customerId,
        String type,
        String coverage,
        Double premium,
        String status
) {}
