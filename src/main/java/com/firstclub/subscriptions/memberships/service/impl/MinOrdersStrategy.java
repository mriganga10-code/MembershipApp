package com.firstclub.subscriptions.memberships.service.impl;

import com.firstclub.subscriptions.memberships.bo.UserStatsBO;
import com.firstclub.subscriptions.memberships.entity.TierCriteria;
import com.firstclub.subscriptions.memberships.enums.CriteriaType;
import com.firstclub.subscriptions.memberships.service.TierCriteriaStrategy;

import org.springframework.stereotype.Component;

@Component
public class MinOrdersStrategy implements TierCriteriaStrategy {

    @Override
    public CriteriaType getType() {
        return CriteriaType.MIN_ORDERS;
    }

    @Override
    public boolean isSatisfied(final UserStatsBO stats, final TierCriteria criteria) {
        final int threshold = Integer.parseInt(criteria.getThresholdValue().trim());
        return stats.getTotalOrders() >= threshold;
    }
}
