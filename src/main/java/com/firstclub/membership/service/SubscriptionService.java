package com.firstclub.membership.service;

import com.firstclub.membership.config.MembershipProperties;
import com.firstclub.membership.domain.eligibility.TierEligibilityEvaluator;
import com.firstclub.membership.domain.entity.MembershipEntity;
import com.firstclub.membership.domain.entity.UserEntity;
import com.firstclub.membership.domain.enums.SubscriptionStatus;
import com.firstclub.membership.domain.enums.TierCode;
import com.firstclub.membership.domain.repository.MembershipRepository;
import com.firstclub.membership.dto.request.ChangeTierRequest;
import com.firstclub.membership.dto.request.SubscribeRequest;
import com.firstclub.membership.dto.response.MembershipStatusResponse;
import com.firstclub.membership.dto.response.SubscriptionResponse;
import com.firstclub.membership.exception.MembershipException;
import com.firstclub.membership.mapper.MembershipMapper;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Manages subscription lifecycle with per-user locks for concurrent safety
 * and optimistic locking (@Version) as a second line of defense.
 */
@Service
public class SubscriptionService {

    private final MembershipRepository membershipRepository;
    private final CatalogService catalogService;
    private final TierEligibilityEvaluator tierEvaluator;
    private final MembershipMapper mapper;
    private final MembershipProperties properties;
    private final ConcurrentHashMap<String, ReentrantLock> userLocks = new ConcurrentHashMap<>();

    public SubscriptionService(
            MembershipRepository membershipRepository,
            CatalogService catalogService,
            TierEligibilityEvaluator tierEvaluator,
            MembershipMapper mapper,
            MembershipProperties properties) {
        this.membershipRepository = membershipRepository;
        this.catalogService = catalogService;
        this.tierEvaluator = tierEvaluator;
        this.mapper = mapper;
        this.properties = properties;
    }

    @Transactional
    public MembershipStatusResponse getStatus(String externalUserId) {
        UserEntity user = catalogService.requireUser(externalUserId);
        MembershipEntity membership = findActiveMembership(user.getId()).orElse(null);

        TierCode eligibleTier = tierEvaluator.evaluateEligibleTier(user);
        List<TierCode> selectableTiers = tierEvaluator.getSelectableTiers(user);

        return mapper.toStatusResponse(user, membership, eligibleTier, selectableTiers, properties);
    }

    @Transactional
    public SubscriptionResponse subscribe(String externalUserId, SubscribeRequest request) {
        return withUserLock(externalUserId, () -> {
            UserEntity user = catalogService.requireUser(externalUserId);

            membershipRepository
                    .findFirstByUserIdAndStatusOrderByCreatedAtDesc(user.getId(), SubscriptionStatus.ACTIVE)
                    .ifPresent(existing -> {
                        existing.markExpiredIfNeeded();
                        if (existing.isActive()) {
                            throw new MembershipException(
                                    "ACTIVE_MEMBERSHIP_EXISTS",
                                    "User already has an active membership. Cancel or wait for expiry.");
                        }
                    });

            if (!tierEvaluator.canSelectTier(user, request.tierCode())) {
                throw new MembershipException(
                        "TIER_NOT_ELIGIBLE",
                        "User is not eligible for tier: " + request.tierCode());
            }

            MembershipProperties.PlanConfig plan = catalogService.getPlanConfig(request.planCode());
            MembershipEntity membership = new MembershipEntity(
                    user,
                    plan.getCode(),
                    request.tierCode(),
                    plan.getPrice(),
                    plan.getDurationDays());

            return mapper.toSubscriptionResponse(
                    membershipRepository.save(membership),
                    "Subscription created successfully");
        });
    }

    @Transactional
    public SubscriptionResponse upgradeTier(String externalUserId, ChangeTierRequest request) {
        return changeTier(externalUserId, request, true);
    }

    @Transactional
    public SubscriptionResponse downgradeTier(String externalUserId, ChangeTierRequest request) {
        return changeTier(externalUserId, request, false);
    }

    @Transactional
    public SubscriptionResponse cancel(String externalUserId) {
        return withUserLock(externalUserId, () -> {
            UserEntity user = catalogService.requireUser(externalUserId);
            MembershipEntity membership = requireActiveMembership(user.getId());
            membership.cancel();
            return mapper.toSubscriptionResponse(
                    membershipRepository.save(membership),
                    "Membership cancelled successfully");
        });
    }

    @Transactional(readOnly = true)
    public TierCode getEligibleTier(UserEntity user) {
        return tierEvaluator.evaluateEligibleTier(user);
    }

    @Transactional(readOnly = true)
    public Optional<MembershipEntity> findActiveMembership(Long userId) {
        return membershipRepository
                .findFirstByUserIdAndStatusOrderByCreatedAtDesc(userId, SubscriptionStatus.ACTIVE)
                .filter(MembershipEntity::isActive);
    }

    @Transactional
    public void autoUpgradeTierIfEligible(UserEntity user, MembershipEntity membership) {
        TierCode eligibleTier = tierEvaluator.evaluateEligibleTier(user);
        if (tierEvaluator.canUpgradeTo(user, membership.getTierCode(), eligibleTier)) {
            membership.changeTier(eligibleTier);
            membershipRepository.save(membership);
        }
    }

    private SubscriptionResponse changeTier(String externalUserId, ChangeTierRequest request, boolean upgrade) {
        return withUserLock(externalUserId, () -> {
            UserEntity user = catalogService.requireUser(externalUserId);
            MembershipEntity membership = requireActiveMembership(user.getId());
            TierCode currentTier = membership.getTierCode();
            TierCode targetTier = request.tierCode();

            if (currentTier == targetTier) {
                throw new MembershipException("SAME_TIER", "Membership is already on tier: " + targetTier);
            }

            boolean allowed = upgrade
                    ? tierEvaluator.canUpgradeTo(user, currentTier, targetTier)
                    : tierEvaluator.canDowngradeTo(currentTier, targetTier);

            if (!allowed) {
                throw new MembershipException(
                        upgrade ? "UPGRADE_NOT_ALLOWED" : "DOWNGRADE_NOT_ALLOWED",
                        (upgrade ? "Upgrade" : "Downgrade") + " to " + targetTier + " is not allowed");
            }

            membership.changeTier(targetTier);
            return mapper.toSubscriptionResponse(
                    membershipRepository.save(membership),
                    "Membership tier updated to " + targetTier);
        });
    }

    private MembershipEntity requireActiveMembership(Long userId) {
        MembershipEntity membership = membershipRepository
                .findFirstByUserIdAndStatusOrderByCreatedAtDesc(userId, SubscriptionStatus.ACTIVE)
                .orElseThrow(() -> new MembershipException(
                        "NO_ACTIVE_MEMBERSHIP",
                        "No active membership found for user"));

        membership.markExpiredIfNeeded();
        if (!membership.isActive()) {
            membershipRepository.save(membership);
            throw new MembershipException("MEMBERSHIP_EXPIRED", "Membership has expired");
        }
        return membership;
    }


    private SubscriptionResponse withUserLock(String externalUserId, java.util.function.Supplier<SubscriptionResponse> action) {
        ReentrantLock lock = userLocks.computeIfAbsent(externalUserId, id -> new ReentrantLock());
        lock.lock();
        try {
            return action.get();
        } catch (OptimisticLockingFailureException ex) {
            throw new MembershipException(
                    "CONCURRENT_MODIFICATION",
                    "Membership was modified concurrently. Please retry.");
        } finally {
            lock.unlock();
        }
    }
}
