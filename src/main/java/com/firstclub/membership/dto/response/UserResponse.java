package com.firstclub.membership.dto.response;

import com.firstclub.membership.domain.enums.UserCohort;

public record UserResponse(
        Long id,
        String externalId,
        String name,
        UserCohort cohort) {
}
