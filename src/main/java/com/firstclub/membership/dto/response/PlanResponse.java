package com.firstclub.membership.dto.response;

import com.firstclub.membership.domain.enums.PlanCode;

import java.math.BigDecimal;

public record PlanResponse(
        PlanCode code,
        String name,
        BigDecimal price,
        int durationDays) {
}
