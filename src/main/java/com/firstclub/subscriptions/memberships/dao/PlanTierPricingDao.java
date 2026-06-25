package com.firstclub.subscriptions.memberships.dao;

import com.firstclub.subscriptions.memberships.entity.MembershipPlan;
import com.firstclub.subscriptions.memberships.entity.MembershipTier;
import com.firstclub.subscriptions.memberships.entity.PlanTierPricing;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PlanTierPricingDao extends JpaRepository<PlanTierPricing, Long> {

    Optional<PlanTierPricing> findByPlanAndTier(MembershipPlan plan, MembershipTier tier);
}
