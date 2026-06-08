package com.firstclub.membership.dto.request;

import com.firstclub.membership.domain.enums.PlanCode;
import com.firstclub.membership.domain.enums.TierCode;
import com.firstclub.membership.domain.enums.UserCohort;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateUserRequest(
        @NotBlank String externalId,
        @NotBlank String name,
        @NotNull UserCohort cohort) {
}
