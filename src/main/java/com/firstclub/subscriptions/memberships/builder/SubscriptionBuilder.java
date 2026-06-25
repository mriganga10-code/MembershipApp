package com.firstclub.subscriptions.memberships.builder;

import com.firstclub.subscriptions.memberships.bo.SubscriptionBO;
import com.firstclub.subscriptions.memberships.dao.SubscriptionDao;
import com.firstclub.subscriptions.memberships.entity.MembershipPlan;
import com.firstclub.subscriptions.memberships.entity.MembershipTier;
import com.firstclub.subscriptions.memberships.entity.Subscription;
import com.firstclub.subscriptions.memberships.entity.User;
import com.firstclub.subscriptions.memberships.enums.SubscriptionStatus;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Component
public class SubscriptionBuilder {

    private final PlanBuilder planBuilder;
    private final TierBuilder tierBuilder;
    private final SubscriptionDao subscriptionDao;

    public SubscriptionBuilder(final PlanBuilder planBuilder,
                               final TierBuilder tierBuilder,
                               final SubscriptionDao subscriptionDao) {
        this.planBuilder = planBuilder;
        this.tierBuilder = tierBuilder;
        this.subscriptionDao = subscriptionDao;
    }

    public SubscriptionBO toBO(final Subscription subscription) {
        if (subscription == null) {
            return null;
        }
        return SubscriptionBO.builder()
                .id(subscription.getId())
                .userId(subscription.getUser().getId())
                .plan(planBuilder.toBO(subscription.getPlan()))
                .currentTier(tierBuilder.toBO(subscription.getCurrentTier()))
                .status(subscription.getStatus())
                .startDate(subscription.getStartDate())
                .expiryDate(subscription.getExpiryDate())
                .pricePaid(subscription.getPricePaid())
                .build();
    }

    public SubscriptionBO toBOWithExpiryView(final Subscription subscription) {
        if (subscription == null) {
            return null;
        }
        final SubscriptionBO bo = toBO(subscription);
        final boolean activePastExpiry =
                subscription.getStatus() == SubscriptionStatus.ACTIVE
                        && subscription.getExpiryDate().isBefore(Instant.now());
        if (!activePastExpiry) {
            return bo;
        }
        return SubscriptionBO.builder()
                .id(bo.getId())
                .userId(bo.getUserId())
                .plan(bo.getPlan())
                .currentTier(bo.getCurrentTier())
                .status(SubscriptionStatus.EXPIRED)
                .startDate(bo.getStartDate())
                .expiryDate(bo.getExpiryDate())
                .pricePaid(bo.getPricePaid())
                .build();
    }

    public Subscription buildActiveSubscription(final User user,
                                                final MembershipPlan plan,
                                                final MembershipTier currentTier,
                                                final BigDecimal pricePaid) {
        final Instant start = Instant.now();
        final Instant expiry = start.plus(plan.getDurationDays(), ChronoUnit.DAYS);

        final Subscription subscription = new Subscription();
        subscription.setUser(user);
        subscription.setPlan(plan);
        subscription.setCurrentTier(currentTier);
        subscription.setStatus(SubscriptionStatus.ACTIVE);
        subscription.setStartDate(start);
        subscription.setExpiryDate(expiry);
        subscription.setPricePaid(pricePaid);
        return subscription;
    }

    /**
     * Builds a SCHEDULED subscription that will activate when the predecessor expires.
     * Start = predecessor expiry; expiry = start + new plan duration. Not persisted here.
     */
    public Subscription buildScheduledSubscription(final User user,
                                                   final MembershipPlan plan,
                                                   final MembershipTier currentTier,
                                                   final BigDecimal pricePaid,
                                                   final Subscription predecessor) {
        final Instant start = predecessor.getExpiryDate();
        final Instant expiry = start.plus(plan.getDurationDays(), ChronoUnit.DAYS);

        final Subscription subscription = new Subscription();
        subscription.setUser(user);
        subscription.setPlan(plan);
        subscription.setCurrentTier(currentTier);
        subscription.setStatus(SubscriptionStatus.SCHEDULED);
        subscription.setStartDate(start);
        subscription.setExpiryDate(expiry);
        subscription.setPricePaid(pricePaid);
        subscription.setPreviousSubscription(predecessor);
        return subscription;
    }

    public Optional<Subscription> findActiveSubscription(final User user) {
        return subscriptionDao.findByUserAndStatus(user, SubscriptionStatus.ACTIVE);
    }

    public Optional<Subscription> findScheduledSubscription(final User user) {
        return subscriptionDao.findByUserAndStatus(user, SubscriptionStatus.SCHEDULED);
    }

    public List<Subscription> findExpiredActive(final Instant cutoff) {
        return subscriptionDao.findByStatusAndExpiryDateBefore(SubscriptionStatus.ACTIVE, cutoff);
    }

    public Optional<Subscription> findScheduledFollowing(final Long predecessorId) {
        return subscriptionDao.findByPreviousSubscription_IdAndStatus(
                predecessorId, SubscriptionStatus.SCHEDULED);
    }

    public Subscription save(final Subscription subscription) {
        return subscriptionDao.save(subscription);
    }
}
