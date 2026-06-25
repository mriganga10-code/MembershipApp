package com.firstclub.subscriptions.memberships.service.impl;

import com.firstclub.subscriptions.memberships.builder.PricingBuilder;
import com.firstclub.subscriptions.memberships.entity.MembershipPlan;
import com.firstclub.subscriptions.memberships.entity.MembershipTier;
import com.firstclub.subscriptions.memberships.exception.PricingNotFoundException;
import com.firstclub.subscriptions.memberships.service.PricingService;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class PricingServiceImpl implements PricingService {

    private final PricingBuilder pricingBuilder;

    public PricingServiceImpl(final PricingBuilder pricingBuilder) {
        this.pricingBuilder = pricingBuilder;
    }

    @Override
    public BigDecimal resolvePrice(final MembershipPlan plan,
                                   final MembershipTier requestedTier,
                                   final MembershipTier earnedFloor) {
        final boolean tierIsEarned = requestedTier.getRank() <= earnedFloor.getRank();
        if (tierIsEarned) {
            return plan.getPrice();
        }
        return pricingBuilder.findMatrixPrice(plan, requestedTier)
                .orElseThrow(() -> new PricingNotFoundException(
                        "No pricing configured for plan=" + plan.getPlanType()
                                + " tier=" + requestedTier.getTierLevel()));
    }
}
