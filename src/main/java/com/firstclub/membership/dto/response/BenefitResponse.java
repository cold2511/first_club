package com.firstclub.membership.dto.response;

import com.firstclub.membership.domain.enums.BenefitType;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record BenefitResponse(
        BenefitType type,
        boolean enabled,
        Map<String, Object> details) {

    public static BenefitResponse of(BenefitType type, boolean enabled, Map<String, Object> details) {
        return new BenefitResponse(type, enabled, details);
    }
}
