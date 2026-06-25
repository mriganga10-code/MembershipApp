package com.firstclub.subscriptions.memberships.config;

import com.firstclub.subscriptions.memberships.dao.MembershipPlanDao;
import com.firstclub.subscriptions.memberships.dao.MembershipTierDao;
import com.firstclub.subscriptions.memberships.dao.PlanTierPricingDao;
import com.firstclub.subscriptions.memberships.dao.TierCriteriaDao;
import com.firstclub.subscriptions.memberships.entity.MembershipPlan;
import com.firstclub.subscriptions.memberships.entity.MembershipTier;
import com.firstclub.subscriptions.memberships.entity.PlanTierPricing;
import com.firstclub.subscriptions.memberships.entity.TierCriteria;
import com.firstclub.subscriptions.memberships.enums.PlanType;
import com.firstclub.subscriptions.memberships.enums.TierLevel;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Order(1)
public class CatalogSeeder {

    private static final Logger log = LoggerFactory.getLogger(CatalogSeeder.class);

    private final CatalogProperties catalogProperties;
    private final MembershipPlanDao membershipPlanDao;
    private final MembershipTierDao membershipTierDao;
    private final PlanTierPricingDao planTierPricingDao;
    private final TierCriteriaDao tierCriteriaDao;

    public CatalogSeeder(final CatalogProperties catalogProperties,
                         final MembershipPlanDao membershipPlanDao,
                         final MembershipTierDao membershipTierDao,
                         final PlanTierPricingDao planTierPricingDao,
                         final TierCriteriaDao tierCriteriaDao) {
        this.catalogProperties = catalogProperties;
        this.membershipPlanDao = membershipPlanDao;
        this.membershipTierDao = membershipTierDao;
        this.planTierPricingDao = planTierPricingDao;
        this.tierCriteriaDao = tierCriteriaDao;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void seed() {
        log.info("Seeding membership catalog from configuration...");
        seedPlans();
        seedTiers();
        seedPricing();
        seedCriteria();
        log.info("Catalog seeding complete.");
    }

    private void seedPlans() {
        for (final CatalogProperties.PlanConfig config : catalogProperties.getPlans()) {
            final MembershipPlan plan = membershipPlanDao.findByPlanType(config.getPlanType())
                    .orElseGet(MembershipPlan::new);
            plan.setPlanType(config.getPlanType());
            plan.setDurationDays(config.getDurationDays());
            plan.setPrice(config.getPrice());
            plan.setActive(true);
            membershipPlanDao.save(plan);
        }
    }

    private void seedTiers() {
        for (final CatalogProperties.TierConfig config : catalogProperties.getTiers()) {
            final MembershipTier tier = membershipTierDao.findByTierLevel(config.getTierLevel())
                    .orElseGet(MembershipTier::new);
            tier.setTierLevel(config.getTierLevel());
            tier.setName(config.getName());
            tier.setRank(config.getRank());
            tier.setActive(true);
            membershipTierDao.save(tier);
        }
    }

    private void seedPricing() {
        for (final CatalogProperties.PricingConfig config : catalogProperties.getPricing()) {
            final MembershipPlan plan = requirePlan(config.getPlanType());
            final MembershipTier tier = requireTier(config.getTierLevel());
            final PlanTierPricing pricing = planTierPricingDao.findByPlanAndTier(plan, tier)
                    .orElseGet(PlanTierPricing::new);
            pricing.setPlan(plan);
            pricing.setTier(tier);
            pricing.setPrice(config.getPrice());
            pricing.setActive(true);
            planTierPricingDao.save(pricing);
        }
    }

    private void seedCriteria() {
        for (final CatalogProperties.TierConfig tierConfig : catalogProperties.getTiers()) {
            if (tierConfig.getCriteria() == null) {
                continue;
            }
            final MembershipTier tier = requireTier(tierConfig.getTierLevel());
            for (final CatalogProperties.CriteriaConfig config : tierConfig.getCriteria()) {
                final TierCriteria criteria =
                        tierCriteriaDao.findByTierAndCriteriaType(tier, config.getCriteriaType())
                                .orElseGet(TierCriteria::new);
                criteria.setTier(tier);
                criteria.setCriteriaType(config.getCriteriaType());
                criteria.setThresholdValue(config.getThresholdValue());
                criteria.setActive(true);
                tierCriteriaDao.save(criteria);
            }
        }
    }

    private MembershipPlan requirePlan(final PlanType planType) {
        return membershipPlanDao.findByPlanType(planType)
                .orElseThrow(() -> new IllegalStateException(
                        "Plan not seeded before pricing/criteria: " + planType));
    }

    private MembershipTier requireTier(final TierLevel tierLevel) {
        return membershipTierDao.findByTierLevel(tierLevel)
                .orElseThrow(() -> new IllegalStateException(
                        "Tier not seeded before pricing/criteria: " + tierLevel));
    }
}
