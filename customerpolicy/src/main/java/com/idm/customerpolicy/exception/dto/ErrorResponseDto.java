package com.idm.customerpolicy.exception.dto;

import java.util.List;

public record ErrorResponseDto(
        String code,
        String message,
        List<ErrorDetailDto> details
) {}