package com.firstclub.membership.dto.request;

import com.firstclub.membership.domain.enums.PlanCode;
import com.firstclub.membership.domain.enums.TierCode;
import jakarta.validation.constraints.NotNull;

public record SubscribeRequest(
        @NotNull PlanCode planCode,
        @NotNull TierCode tierCode) {
}
