package com.firstclub.membership.dto.request;

import com.firstclub.membership.domain.enums.TierCode;
import jakarta.validation.constraints.NotNull;

public record ChangeTierRequest(@NotNull TierCode tierCode) {
}
