package com.firstclub.subscriptions.memberships.config;

import com.firstclub.subscriptions.memberships.enums.CriteriaType;
import com.firstclub.subscriptions.memberships.enums.PlanType;
import com.firstclub.subscriptions.memberships.enums.TierLevel;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@ConfigurationProperties(prefix = "catalog")
public class CatalogProperties {

    private List<PlanConfig> plans;
    private List<TierConfig> tiers;
    private List<PricingConfig> pricing;

    @Getter
    @Setter
    public static class PlanConfig {
        private PlanType planType;
        private int durationDays;
        private BigDecimal price;
    }

    @Getter
    @Setter
    public static class TierConfig {
        private TierLevel tierLevel;
        private String name;
        private int rank;
        private List<CriteriaConfig> criteria;
    }

    @Getter
    @Setter
    public static class CriteriaConfig {
        private CriteriaType criteriaType;
        private String thresholdValue;
    }

    @Getter
    @Setter
    public static class PricingConfig {
        private PlanType planType;
        private TierLevel tierLevel;
        private BigDecimal price;
    }
}
