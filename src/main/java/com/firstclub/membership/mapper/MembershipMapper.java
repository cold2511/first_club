package com.firstclub.membership.mapper;

import com.firstclub.membership.config.MembershipProperties;
import com.firstclub.membership.domain.entity.MembershipEntity;
import com.firstclub.membership.domain.entity.UserEntity;
import com.firstclub.membership.domain.enums.TierCode;
import com.firstclub.membership.dto.response.BenefitResponse;
import com.firstclub.membership.dto.response.MembershipStatusResponse;
import com.firstclub.membership.dto.response.PlanResponse;
import com.firstclub.membership.dto.response.SubscriptionResponse;
import com.firstclub.membership.dto.response.TierResponse;
import com.firstclub.membership.dto.response.UserResponse;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class MembershipMapper {

    public PlanResponse toPlanResponse(MembershipProperties.PlanConfig plan) {
        return new PlanResponse(plan.getCode(), plan.getName(), plan.getPrice(), plan.getDurationDays());
    }

    public TierResponse toTierResponse(MembershipProperties.TierConfig tier) {
        List<BenefitResponse> benefits = tier.getBenefits().stream()
                .map(this::toBenefitResponse)
                .toList();

        MembershipProperties.EligibilityConfig eligibility = tier.getEligibility();
        TierResponse.EligibilityResponse eligibilityResponse = new TierResponse.EligibilityResponse(
                eligibility.getMinOrders(),
                eligibility.getMinMonthlyOrderValue(),
                eligibility.getAllowedCohorts());

        return new TierResponse(
                tier.getCode(),
                tier.getDisplayName(),
                tier.getRank(),
                benefits,
                eligibilityResponse);
    }

    public BenefitResponse toBenefitResponse(MembershipProperties.BenefitConfig benefit) {
        Map<String, Object> details = new HashMap<>();
        if (benefit.getMinOrderValue() != null) {
            details.put("minOrderValue", benefit.getMinOrderValue());
        }
        if (benefit.getDiscountPercent() != null) {
            details.put("discountPercent", benefit.getDiscountPercent());
        }
        if (benefit.getApplicableCategories() != null && !benefit.getApplicableCategories().isEmpty()) {
            details.put("applicableCategories", benefit.getApplicableCategories());
        }
        if (benefit.getHoursBeforePublic() != null) {
            details.put("hoursBeforePublic", benefit.getHoursBeforePublic());
        }
        return BenefitResponse.of(benefit.getType(), benefit.isEnabled(), details);
    }

    public List<BenefitResponse> benefitsForTier(TierCode tierCode, MembershipProperties properties) {
        return properties.getTiers().stream()
                .filter(t -> t.getCode() == tierCode)
                .flatMap(t -> t.getBenefits().stream())
                .map(this::toBenefitResponse)
                .toList();
    }

    public MembershipStatusResponse toStatusResponse(
            UserEntity user,
            MembershipEntity membership,
            TierCode eligibleTier,
            List<TierCode> selectableTiers,
            MembershipProperties properties) {
        if (membership == null || !membership.isActive()) {
            return new MembershipStatusResponse(
                    user.getExternalId(),
                    user.getName(),
                    false,
                    null,
                    null,
                    membership != null ? membership.getStatus() : null,
                    null,
                    null,
                    null,
                    0,
                    eligibleTier,
                    selectableTiers,
                    List.of());
        }

        long daysRemaining = ChronoUnit.DAYS.between(Instant.now(), membership.getExpiryDate());
        if (daysRemaining < 0) {
            daysRemaining = 0;
        }

        return new MembershipStatusResponse(
                user.getExternalId(),
                user.getName(),
                true,
                membership.getPlanCode(),
                membership.getTierCode(),
                membership.getStatus(),
                membership.getPricePaid(),
                membership.getStartDate(),
                membership.getExpiryDate(),
                daysRemaining,
                eligibleTier,
                selectableTiers,
                benefitsForTier(membership.getTierCode(), properties));
    }

    public SubscriptionResponse toSubscriptionResponse(MembershipEntity membership, String message) {
        return new SubscriptionResponse(
                membership.getId(),
                membership.getUser().getExternalId(),
                membership.getPlanCode(),
                membership.getTierCode(),
                membership.getPricePaid(),
                membership.getStartDate(),
                membership.getExpiryDate(),
                message);
    }

    public UserResponse toUserResponse(UserEntity user) {
        return new UserResponse(user.getId(), user.getExternalId(), user.getName(), user.getCohort());
    }
}
