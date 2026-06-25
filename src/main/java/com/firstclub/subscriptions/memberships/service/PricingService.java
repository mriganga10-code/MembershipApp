package com.firstclub.subscriptions.memberships.service;

import com.firstclub.subscriptions.memberships.entity.MembershipPlan;
import com.firstclub.subscriptions.memberships.entity.MembershipTier;

import java.math.BigDecimal;

public interface PricingService {
    BigDecimal resolvePrice(MembershipPlan plan, MembershipTier requestedTier, MembershipTier earnedFloor);
}
