package com.firstclub.subscriptions.memberships.service.impl;

import com.firstclub.subscriptions.memberships.bo.UserStatsBO;
import com.firstclub.subscriptions.memberships.entity.TierCriteria;
import com.firstclub.subscriptions.memberships.enums.CriteriaType;
import com.firstclub.subscriptions.memberships.service.TierCriteriaStrategy;

import org.springframework.stereotype.Component;

@Component
public class CohortStrategy implements TierCriteriaStrategy {

    @Override
    public CriteriaType getType() {
        return CriteriaType.COHORT;
    }

    @Override
    public boolean isSatisfied(final UserStatsBO stats, final TierCriteria criteria) {
        final String requiredCohort = criteria.getThresholdValue().trim();
        return requiredCohort.equalsIgnoreCase(stats.getCohort());
    }
}
