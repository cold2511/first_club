package com.firstclub.membership.config;

import com.firstclub.membership.domain.enums.BenefitType;
import com.firstclub.membership.domain.enums.PlanCode;
import com.firstclub.membership.domain.enums.TierCode;
import com.firstclub.membership.domain.enums.UserCohort;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@ConfigurationProperties(prefix = "membership")
public class MembershipProperties {

    private List<PlanConfig> plans = new ArrayList<>();
    private List<TierConfig> tiers = new ArrayList<>();

    public List<PlanConfig> getPlans() {
        return plans;
    }

    public void setPlans(List<PlanConfig> plans) {
        this.plans = plans;
    }

    public List<TierConfig> getTiers() {
        return tiers;
    }

    public void setTiers(List<TierConfig> tiers) {
        this.tiers = tiers;
    }

    public static class PlanConfig {
        private PlanCode code;
        private String name;
        private BigDecimal price;
        private int durationDays;

        public PlanCode getCode() {
            return code;
        }

        public void setCode(PlanCode code) {
            this.code = code;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public BigDecimal getPrice() {
            return price;
        }

        public void setPrice(BigDecimal price) {
            this.price = price;
        }

        public int getDurationDays() {
            return durationDays;
        }

        public void setDurationDays(int durationDays) {
            this.durationDays = durationDays;
        }
    }

    public static class TierConfig {
        private TierCode code;
        private int rank;
        private String displayName;
        private List<BenefitConfig> benefits = new ArrayList<>();
        private EligibilityConfig eligibility = new EligibilityConfig();

        public TierCode getCode() {
            return code;
        }

        public void setCode(TierCode code) {
            this.code = code;
        }

        public int getRank() {
            return rank;
        }

        public void setRank(int rank) {
            this.rank = rank;
        }

        public String getDisplayName() {
            return displayName;
        }

        public void setDisplayName(String displayName) {
            this.displayName = displayName;
        }

        public List<BenefitConfig> getBenefits() {
            return benefits;
        }

        public void setBenefits(List<BenefitConfig> benefits) {
            this.benefits = benefits;
        }

        public EligibilityConfig getEligibility() {
            return eligibility;
        }

        public void setEligibility(EligibilityConfig eligibility) {
            this.eligibility = eligibility;
        }
    }

    public static class BenefitConfig {
        private BenefitType type;
        private boolean enabled;
        private BigDecimal minOrderValue;
        private Integer discountPercent;
        private List<String> applicableCategories = new ArrayList<>();
        private Integer hoursBeforePublic;

        public BenefitType getType() {
            return type;
        }

        public void setType(BenefitType type) {
            this.type = type;
        }

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public BigDecimal getMinOrderValue() {
            return minOrderValue;
        }

        public void setMinOrderValue(BigDecimal minOrderValue) {
            this.minOrderValue = minOrderValue;
        }

        public Integer getDiscountPercent() {
            return discountPercent;
        }

        public void setDiscountPercent(Integer discountPercent) {
            this.discountPercent = discountPercent;
        }

        public List<String> getApplicableCategories() {
            return applicableCategories;
        }

        public void setApplicableCategories(List<String> applicableCategories) {
            this.applicableCategories = applicableCategories;
        }

        public Integer getHoursBeforePublic() {
            return hoursBeforePublic;
        }

        public void setHoursBeforePublic(Integer hoursBeforePublic) {
            this.hoursBeforePublic = hoursBeforePublic;
        }
    }

    public static class EligibilityConfig {
        private int minOrders;
        private BigDecimal minMonthlyOrderValue = BigDecimal.ZERO;
        private List<UserCohort> allowedCohorts = new ArrayList<>();

        public int getMinOrders() {
            return minOrders;
        }

        public void setMinOrders(int minOrders) {
            this.minOrders = minOrders;
        }

        public BigDecimal getMinMonthlyOrderValue() {
            return minMonthlyOrderValue;
        }

        public void setMinMonthlyOrderValue(BigDecimal minMonthlyOrderValue) {
            this.minMonthlyOrderValue = minMonthlyOrderValue;
        }

        public List<UserCohort> getAllowedCohorts() {
            return allowedCohorts;
        }

        public void setAllowedCohorts(List<UserCohort> allowedCohorts) {
            this.allowedCohorts = allowedCohorts;
        }
    }
}
