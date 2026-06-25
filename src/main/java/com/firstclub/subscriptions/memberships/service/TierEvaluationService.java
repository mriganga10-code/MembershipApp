package com.firstclub.subscriptions.memberships.service;

import com.firstclub.subscriptions.memberships.entity.MembershipTier;
import com.firstclub.subscriptions.memberships.entity.User;

import java.util.Optional;

public interface TierEvaluationService {

    /**
     * Returns the highest active tier the user currently qualifies for based on their
     * stats, or empty if they qualify for none above the base.
     */
    Optional<MembershipTier> evaluateHighestQualifyingTier(User user);

    /**
     * Evaluates the user and, if they qualify for a tier above their earned floor,
     * raises the floor and promotes the current ACTIVE subscription's tier.
     * Returns true if a promotion occurred.
     */
    boolean evaluateAndPromote(Long userId);
}
