package com.firstclub.subscriptions.memberships.service.impl;

import com.firstclub.subscriptions.memberships.bo.UserStatsBO;
import com.firstclub.subscriptions.memberships.entity.TierCriteria;
import com.firstclub.subscriptions.memberships.enums.CriteriaType;
import com.firstclub.subscriptions.memberships.service.TierCriteriaStrategy;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class MinMonthlySpendStrategy implements TierCriteriaStrategy {

    @Override
    public CriteriaType getType() {
        return CriteriaType.MIN_MONTHLY_SPEND;
    }

    @Override
    public boolean isSatisfied(final UserStatsBO stats, final TierCriteria criteria) {
        final BigDecimal threshold = new BigDecimal(criteria.getThresholdValue().trim());
        return stats.getMonthlyOrderValue().compareTo(threshold) >= 0;
    }
}
