package com.firstclub.membership.service;

import com.firstclub.membership.domain.entity.MembershipEntity;
import com.firstclub.membership.domain.entity.OrderEntity;
import com.firstclub.membership.domain.entity.UserEntity;
import com.firstclub.membership.domain.enums.TierCode;
import com.firstclub.membership.domain.repository.OrderRepository;
import com.firstclub.membership.dto.request.PlaceOrderRequest;
import com.firstclub.membership.dto.response.OrderResponse;
import com.firstclub.membership.exception.MembershipException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Service
public class OrderService {

    private final CatalogService catalogService;
    private final OrderRepository orderRepository;
    private final SubscriptionService subscriptionService;

    public OrderService(
            CatalogService catalogService,
            OrderRepository orderRepository,
            SubscriptionService subscriptionService) {
        this.catalogService = catalogService;
        this.orderRepository = orderRepository;
        this.subscriptionService = subscriptionService;
    }

    @Transactional
    public OrderResponse placeOrder(String externalUserId, PlaceOrderRequest request) {
        if (orderRepository.existsByOrderReference(request.orderReference())) {
            throw new MembershipException(
                    "DUPLICATE_ORDER",
                    "Order reference already exists: " + request.orderReference());
        }

        UserEntity user = catalogService.requireUser(externalUserId);
        TierCode tierBeforeOrder = subscriptionService.getEligibleTier(user);

        OrderEntity order = new OrderEntity(
                user,
                request.orderReference(),
                request.amount(),
                Instant.now());
        OrderEntity saved = orderRepository.save(order);

        TierCode eligibleAfterOrder = subscriptionService.getEligibleTier(user);
        Optional<MembershipEntity> activeMembership = subscriptionService.findActiveMembership(user.getId());

        boolean tierUpgraded = false;
        TierCode resultingTier = eligibleAfterOrder;

        if (activeMembership.isPresent()) {
            MembershipEntity membership = activeMembership.get();
            TierCode membershipTierBefore = membership.getTierCode();
            subscriptionService.autoUpgradeTierIfEligible(user, membership);
            resultingTier = subscriptionService.findActiveMembership(user.getId())
                    .map(MembershipEntity::getTierCode)
                    .orElse(eligibleAfterOrder);
            tierUpgraded = resultingTier.ordinal() > membershipTierBefore.ordinal();
        }

        return new OrderResponse(
                saved.getId(),
                saved.getOrderReference(),
                saved.getAmount(),
                saved.getPlacedAt(),
                new OrderResponse.TierCodeSnapshot(resultingTier, tierUpgraded));
    }
}
