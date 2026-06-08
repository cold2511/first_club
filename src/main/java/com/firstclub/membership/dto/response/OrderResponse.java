package com.firstclub.membership.dto.response;

import java.math.BigDecimal;
import java.time.Instant;

public record OrderResponse(
        Long orderId,
        String orderReference,
        BigDecimal amount,
        Instant placedAt,
        TierCodeSnapshot tierSnapshot) {

    public record TierCodeSnapshot(
            com.firstclub.membership.domain.enums.TierCode eligibleTier,
            boolean tierUpgraded) {
    }
}
