package com.firstclub.subscriptions.memberships.service;

import com.firstclub.subscriptions.memberships.bo.UserStatsBO;
import com.firstclub.subscriptions.memberships.entity.TierCriteria;
import com.firstclub.subscriptions.memberships.enums.CriteriaType;

/**
 * Strategy for evaluating one type of tier criterion against a user's stats.
 * Each CriteriaType has exactly one strategy implementation.
 */
public interface TierCriteriaStrategy {

    CriteriaType getType();

    boolean isSatisfied(UserStatsBO stats, TierCriteria criteria);
}
