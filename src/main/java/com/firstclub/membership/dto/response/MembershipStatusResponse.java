package com.firstclub.membership.dto.response;

import com.firstclub.membership.domain.enums.PlanCode;
import com.firstclub.membership.domain.enums.SubscriptionStatus;
import com.firstclub.membership.domain.enums.TierCode;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record MembershipStatusResponse(
        String userId,
        String userName,
        boolean hasActiveMembership,
        PlanCode planCode,
        TierCode tierCode,
        SubscriptionStatus status,
        BigDecimal pricePaid,
        Instant startDate,
        Instant expiryDate,
        long daysRemaining,
        TierCode eligibleTier,
        List<TierCode> selectableTiers,
        List<BenefitResponse> activeBenefits) {
}
