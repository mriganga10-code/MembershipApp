package com.firstclub.subscriptions.memberships.builder;

import com.firstclub.subscriptions.memberships.bo.PlanBO;
import com.firstclub.subscriptions.memberships.dao.MembershipPlanDao;
import com.firstclub.subscriptions.memberships.entity.MembershipPlan;
import com.firstclub.subscriptions.memberships.enums.PlanType;
import com.firstclub.subscriptions.memberships.exception.ResourceNotFoundException;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PlanBuilder {

    private final MembershipPlanDao membershipPlanDao;

    public PlanBuilder(final MembershipPlanDao membershipPlanDao) {
        this.membershipPlanDao = membershipPlanDao;
    }

    public PlanBO toBO(final MembershipPlan plan) {
        if (plan == null) {
            return null;
        }
        return PlanBO.builder()
                .id(plan.getId())
                .planType(plan.getPlanType())
                .durationDays(plan.getDurationDays())
                .price(plan.getPrice())
                .build();
    }

    public List<PlanBO> getActivePlans() {
        return membershipPlanDao.findByActiveTrueOrderByPriceAsc()
                .stream()
                .map(this::toBO)
                .toList();
    }

    public MembershipPlan requirePlan(final PlanType planType) {
        return membershipPlanDao.findByPlanType(planType)
                .orElseThrow(() -> new ResourceNotFoundException("Plan not found: " + planType));
    }
}
