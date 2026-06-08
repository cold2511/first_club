package com.firstclub.membership.dto.response;

import com.firstclub.membership.domain.enums.PlanCode;
import com.firstclub.membership.domain.enums.TierCode;

import java.math.BigDecimal;
import java.time.Instant;

public record SubscriptionResponse(
        Long membershipId,
        String userId,
        PlanCode planCode,
        TierCode tierCode,
        BigDecimal pricePaid,
        Instant startDate,
        Instant expiryDate,
        String message) {
}
