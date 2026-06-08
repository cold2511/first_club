package com.firstclub.membership.controller;

import com.firstclub.membership.dto.request.ChangeTierRequest;
import com.firstclub.membership.dto.request.CreateUserRequest;
import com.firstclub.membership.dto.request.PlaceOrderRequest;
import com.firstclub.membership.dto.request.SubscribeRequest;
import com.firstclub.membership.dto.response.MembershipStatusResponse;
import com.firstclub.membership.dto.response.OrderResponse;
import com.firstclub.membership.dto.response.PlanResponse;
import com.firstclub.membership.dto.response.SubscriptionResponse;
import com.firstclub.membership.dto.response.TierResponse;
import com.firstclub.membership.dto.response.UserResponse;
import com.firstclub.membership.service.CatalogService;
import com.firstclub.membership.service.OrderService;
import com.firstclub.membership.service.SubscriptionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class MembershipController {

    private final CatalogService catalogService;
    private final SubscriptionService subscriptionService;
    private final OrderService orderService;

    public MembershipController(
            CatalogService catalogService,
            SubscriptionService subscriptionService,
            OrderService orderService) {
        this.catalogService = catalogService;
        this.subscriptionService = subscriptionService;
        this.orderService = orderService;
    }

    @GetMapping("/membership/plans")
    public List<PlanResponse> getPlans() {
        return catalogService.getPlans();
    }

    @GetMapping("/membership/tiers")
    public List<TierResponse> getTiers() {
        return catalogService.getTiers();
    }

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createUser(@Valid @RequestBody CreateUserRequest request) {
        return catalogService.createUser(request);
    }

    @PostMapping("/users/{userId}/membership/subscribe")
    @ResponseStatus(HttpStatus.CREATED)
    public SubscriptionResponse subscribe(
            @PathVariable String userId,
            @Valid @RequestBody SubscribeRequest request) {
        return subscriptionService.subscribe(userId, request);
    }

    @PutMapping("/users/{userId}/membership/upgrade")
    public SubscriptionResponse upgrade(
            @PathVariable String userId,
            @Valid @RequestBody ChangeTierRequest request) {
        return subscriptionService.upgradeTier(userId, request);
    }

    @PutMapping("/users/{userId}/membership/downgrade")
    public SubscriptionResponse downgrade(
            @PathVariable String userId,
            @Valid @RequestBody ChangeTierRequest request) {
        return subscriptionService.downgradeTier(userId, request);
    }

    @DeleteMapping("/users/{userId}/membership")
    public SubscriptionResponse cancel(@PathVariable String userId) {
        return subscriptionService.cancel(userId);
    }

    @GetMapping("/users/{userId}/membership/status")
    public MembershipStatusResponse status(@PathVariable String userId) {
        return subscriptionService.getStatus(userId);
    }

    @PostMapping("/users/{userId}/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse placeOrder(
            @PathVariable String userId,
            @Valid @RequestBody PlaceOrderRequest request) {
        return orderService.placeOrder(userId, request);
    }
}
