package com.firstclub.subscriptions.memberships.builder;

import com.firstclub.subscriptions.memberships.dao.PlanTierPricingDao;
import com.firstclub.subscriptions.memberships.entity.MembershipPlan;
import com.firstclub.subscriptions.memberships.entity.MembershipTier;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;

@Component
public class PricingBuilder {

    private final PlanTierPricingDao planTierPricingDao;

    public PricingBuilder(final PlanTierPricingDao planTierPricingDao) {
        this.planTierPricingDao = planTierPricingDao;
    }

    public Optional<BigDecimal> findMatrixPrice(final MembershipPlan plan, final MembershipTier tier) {
        return planTierPricingDao.findByPlanAndTier(plan, tier).map(p -> p.getPrice());
    }
}
