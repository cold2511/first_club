package com.firstclub.membership.domain.entity;

import com.firstclub.membership.domain.enums.PlanCode;
import com.firstclub.membership.domain.enums.SubscriptionStatus;
import com.firstclub.membership.domain.enums.TierCode;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "memberships")
public class MembershipEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PlanCode planCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TierCode tierCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SubscriptionStatus status;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal pricePaid;

    @Column(nullable = false)
    private Instant startDate;

    @Column(nullable = false)
    private Instant expiryDate;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(nullable = false)
    private Instant updatedAt = Instant.now();

    @Version
    private Long version;

    protected MembershipEntity() {
    }

    public MembershipEntity(
            UserEntity user,
            PlanCode planCode,
            TierCode tierCode,
            BigDecimal pricePaid,
            int durationDays) {
        this.user = user;
        this.planCode = planCode;
        this.tierCode = tierCode;
        this.pricePaid = pricePaid;
        this.status = SubscriptionStatus.ACTIVE;
        this.startDate = Instant.now();
        this.expiryDate = this.startDate.plus(durationDays, ChronoUnit.DAYS);
    }

    public boolean isActive() {
        return status == SubscriptionStatus.ACTIVE && Instant.now().isBefore(expiryDate);
    }

    public void cancel() {
        this.status = SubscriptionStatus.CANCELLED;
        this.updatedAt = Instant.now();
    }

    public void changeTier(TierCode newTier) {
        this.tierCode = newTier;
        this.updatedAt = Instant.now();
    }

    public void changePlan(PlanCode newPlan, BigDecimal newPrice, int durationDays) {
        this.planCode = newPlan;
        this.pricePaid = newPrice;
        this.startDate = Instant.now();
        this.expiryDate = this.startDate.plus(durationDays, ChronoUnit.DAYS);
        this.status = SubscriptionStatus.ACTIVE;
        this.updatedAt = Instant.now();
    }

    public void markExpiredIfNeeded() {
        if (status == SubscriptionStatus.ACTIVE && Instant.now().isAfter(expiryDate)) {
            this.status = SubscriptionStatus.EXPIRED;
            this.updatedAt = Instant.now();
        }
    }

    public Long getId() {
        return id;
    }

    public UserEntity getUser() {
        return user;
    }

    public PlanCode getPlanCode() {
        return planCode;
    }

    public TierCode getTierCode() {
        return tierCode;
    }

    public SubscriptionStatus getStatus() {
        return status;
    }

    public BigDecimal getPricePaid() {
        return pricePaid;
    }

    public Instant getStartDate() {
        return startDate;
    }

    public Instant getExpiryDate() {
        return expiryDate;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Long getVersion() {
        return version;
    }
}
