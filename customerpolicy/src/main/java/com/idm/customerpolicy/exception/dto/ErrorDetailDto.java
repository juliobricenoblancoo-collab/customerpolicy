package com.idm.customerpolicy.exception.dto;

public record ErrorDetailDto(
        String field,
        String message
) {}