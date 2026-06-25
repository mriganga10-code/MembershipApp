package com.firstclub.subscriptions.memberships.service.impl;

import com.firstclub.subscriptions.memberships.bo.UserStatsBO;
import com.firstclub.subscriptions.memberships.builder.StandingBuilder;
import com.firstclub.subscriptions.memberships.builder.SubscriptionBuilder;
import com.firstclub.subscriptions.memberships.builder.TierBuilder;
import com.firstclub.subscriptions.memberships.builder.TierCriteriaBuilder;
import com.firstclub.subscriptions.memberships.builder.UserBuilder;
import com.firstclub.subscriptions.memberships.builder.UserStatsBuilder;
import com.firstclub.subscriptions.memberships.entity.MembershipTier;
import com.firstclub.subscriptions.memberships.entity.Subscription;
import com.firstclub.subscriptions.memberships.entity.TierCriteria;
import com.firstclub.subscriptions.memberships.entity.User;
import com.firstclub.subscriptions.memberships.entity.UserMembershipStanding;
import com.firstclub.subscriptions.memberships.service.TierCriteriaStrategy;
import com.firstclub.subscriptions.memberships.service.TierCriteriaStrategyFactory;
import com.firstclub.subscriptions.memberships.service.TierEvaluationService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class TierEvaluationServiceImpl implements TierEvaluationService {

    private final UserBuilder userBuilder;
    private final TierBuilder tierBuilder;
    private final TierCriteriaBuilder tierCriteriaBuilder;
    private final UserStatsBuilder userStatsBuilder;
    private final StandingBuilder standingBuilder;
    private final SubscriptionBuilder subscriptionBuilder;
    private final TierCriteriaStrategyFactory strategyFactory;

    public TierEvaluationServiceImpl(final UserBuilder userBuilder,
                                     final TierBuilder tierBuilder,
                                     final TierCriteriaBuilder tierCriteriaBuilder,
                                     final UserStatsBuilder userStatsBuilder,
                                     final StandingBuilder standingBuilder,
                                     final SubscriptionBuilder subscriptionBuilder,
                                     final TierCriteriaStrategyFactory strategyFactory) {
        this.userBuilder = userBuilder;
        this.tierBuilder = tierBuilder;
        this.tierCriteriaBuilder = tierCriteriaBuilder;
        this.userStatsBuilder = userStatsBuilder;
        this.standingBuilder = standingBuilder;
        this.subscriptionBuilder = subscriptionBuilder;
        this.strategyFactory = strategyFactory;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<MembershipTier> evaluateHighestQualifyingTier(final User user) {
        final UserStatsBO stats = userStatsBuilder.getStatsForEvaluation(user);
        // Highest rank first; return the first tier whose criteria the user satisfies.
        for (final MembershipTier tier : tierBuilder.getActiveTiersByRankDesc()) {
            if (qualifies(stats, tier)) {
                return Optional.of(tier);
            }
        }
        return Optional.empty();
    }

    @Override
    @Transactional
    public boolean evaluateAndPromote(final Long userId) {
        final User user = userBuilder.requireUser(userId);

        final Optional<MembershipTier> qualifying = evaluateHighestQualifyingTier(user);
        if (qualifying.isEmpty()) {
            return false;
        }
        final MembershipTier target = qualifying.get();

        final UserMembershipStanding standing = standingBuilder.findOrCreate(user);
        if (target.getRank() <= standing.getEarnedTierFloor().getRank()) {
            // Already earned at or above this tier — nothing to promote.
            return false;
        }

        // Raise the earned floor (system-driven) ...
        standingBuilder.raiseFloorIfHigher(user, target);

        // ... and promote the current ACTIVE subscription's tier to match.
        final Optional<Subscription> active = subscriptionBuilder.findActiveSubscription(user);
        active.ifPresent(subscription -> {
            if (target.getRank() > subscription.getCurrentTier().getRank()) {
                subscription.setCurrentTier(target);
                subscriptionBuilder.save(subscription);
            }
        });
        return true;
    }

    /**
     * OR semantics: a tier with no criteria is the base (always qualifies); otherwise
     * the user qualifies if ANY active criterion is satisfied.
     */
    private boolean qualifies(final UserStatsBO stats, final MembershipTier tier) {
        final List<TierCriteria> criteria = tierCriteriaBuilder.getActiveCriteria(tier);
        if (criteria.isEmpty()) {
            return true; // base tier (e.g. SILVER) has no criteria
        }
        for (final TierCriteria criterion : criteria) {
            final TierCriteriaStrategy strategy = strategyFactory.getStrategy(criterion.getCriteriaType());
            if (strategy.isSatisfied(stats, criterion)) {
                return true;
            }
        }
        return false;
    }
}
