package com.firstclub.membership.domain.eligibility;

import com.firstclub.membership.config.MembershipProperties;
import com.firstclub.membership.domain.entity.UserEntity;
import com.firstclub.membership.domain.enums.TierCode;
import com.firstclub.membership.domain.repository.OrderRepository;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.List;

/**
 * Evaluates the highest tier a user qualifies for based on configurable criteria:
 * order count, monthly order value, and user cohort.
 */
@Component
public class TierEligibilityEvaluator {

    private final MembershipProperties properties;
    private final OrderRepository orderRepository;

    public TierEligibilityEvaluator(MembershipProperties properties, OrderRepository orderRepository) {
        this.properties = properties;
        this.orderRepository = orderRepository;
    }

    public TierCode evaluateEligibleTier(UserEntity user) {
        long orderCount = orderRepository.countByUserId(user.getId());
        BigDecimal monthlyValue = monthlyOrderValue(user.getId());

        return properties.getTiers().stream()
                .sorted(Comparator.comparing(MembershipProperties.TierConfig::getRank).reversed())
                .filter(tier -> isEligible(user, tier, orderCount, monthlyValue))
                .map(MembershipProperties.TierConfig::getCode)
                .findFirst()
                .orElse(TierCode.SILVER);
    }

    public List<TierCode> getSelectableTiers(UserEntity user) {
        TierCode eligible = evaluateEligibleTier(user);
        int eligibleRank = rankOf(eligible);

        return properties.getTiers().stream()
                .filter(tier -> tier.getRank() <= eligibleRank)
                .sorted(Comparator.comparing(MembershipProperties.TierConfig::getRank))
                .map(MembershipProperties.TierConfig::getCode)
                .toList();
    }

    public boolean canSelectTier(UserEntity user, TierCode requestedTier) {
        return getSelectableTiers(user).contains(requestedTier);
    }

    public boolean canUpgradeTo(UserEntity user, TierCode currentTier, TierCode targetTier) {
        int currentRank = rankOf(currentTier);
        int targetRank = rankOf(targetTier);
        return targetRank > currentRank && canSelectTier(user, targetTier);
    }

    public boolean canDowngradeTo(TierCode currentTier, TierCode targetTier) {
        int currentRank = rankOf(currentTier);
        int targetRank = rankOf(targetTier);
        return targetRank < currentRank && targetRank >= rankOf(TierCode.SILVER);
    }

    private boolean isEligible(
            UserEntity user,
            MembershipProperties.TierConfig tier,
            long orderCount,
            BigDecimal monthlyValue) {
        MembershipProperties.EligibilityConfig criteria = tier.getEligibility();

        boolean cohortMatch = criteria.getAllowedCohorts().contains(user.getCohort());
        boolean orderCountMatch = orderCount >= criteria.getMinOrders();
        boolean valueMatch = monthlyValue.compareTo(criteria.getMinMonthlyOrderValue()) >= 0;

        return cohortMatch && orderCountMatch && valueMatch;
    }

    private BigDecimal monthlyOrderValue(Long userId) {
        YearMonth currentMonth = YearMonth.now(ZoneOffset.UTC);
        Instant monthStart = currentMonth.atDay(1).atStartOfDay().toInstant(ZoneOffset.UTC);
        Instant monthEnd = currentMonth.plusMonths(1).atDay(1).atStartOfDay().toInstant(ZoneOffset.UTC);
        return orderRepository.sumAmountForUserInPeriod(userId, monthStart, monthEnd);
    }

    private int rankOf(TierCode tierCode) {
        return properties.getTiers().stream()
                .filter(t -> t.getCode() == tierCode)
                .map(MembershipProperties.TierConfig::getRank)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Unknown tier: " + tierCode));
    }
}
