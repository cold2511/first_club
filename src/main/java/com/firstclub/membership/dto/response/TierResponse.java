package com.firstclub.membership.dto.response;

import com.firstclub.membership.domain.enums.TierCode;
import com.firstclub.membership.domain.enums.UserCohort;

import java.math.BigDecimal;
import java.util.List;

public record TierResponse(
        TierCode code,
        String displayName,
        int rank,
        List<BenefitResponse> benefits,
        EligibilityResponse eligibility) {

    public record EligibilityResponse(
            int minOrders,
            BigDecimal minMonthlyOrderValue,
            List<UserCohort> allowedCohorts) {
    }
}
