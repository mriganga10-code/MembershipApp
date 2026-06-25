package com.firstclub.subscriptions.memberships.service.impl;

import com.firstclub.subscriptions.memberships.bo.PlanBO;
import com.firstclub.subscriptions.memberships.bo.TierBO;
import com.firstclub.subscriptions.memberships.builder.PlanBuilder;
import com.firstclub.subscriptions.memberships.builder.TierBuilder;
import com.firstclub.subscriptions.memberships.service.MembershipService;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MembershipServiceImpl implements MembershipService {

    private final PlanBuilder planBuilder;
    private final TierBuilder tierBuilder;

    public MembershipServiceImpl(final PlanBuilder planBuilder, final TierBuilder tierBuilder) {
        this.planBuilder = planBuilder;
        this.tierBuilder = tierBuilder;
    }

    @Override
    public List<PlanBO> getActivePlans() {
        return planBuilder.getActivePlans();
    }

    @Override
    public List<TierBO> getActiveTiers() {
        return tierBuilder.getActiveTiers();
    }
}
