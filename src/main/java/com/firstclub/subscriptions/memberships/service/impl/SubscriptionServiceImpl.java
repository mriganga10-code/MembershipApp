package com.firstclub.subscriptions.memberships.service.impl;

import com.firstclub.subscriptions.memberships.bo.CurrentMembershipBO;
import com.firstclub.subscriptions.memberships.bo.SubscriptionBO;
import com.firstclub.subscriptions.memberships.builder.PlanBuilder;
import com.firstclub.subscriptions.memberships.builder.StandingBuilder;
import com.firstclub.subscriptions.memberships.builder.SubscriptionBuilder;
import com.firstclub.subscriptions.memberships.builder.TierBuilder;
import com.firstclub.subscriptions.memberships.builder.UserBuilder;
import com.firstclub.subscriptions.memberships.dto.request.CancelRequest;
import com.firstclub.subscriptions.memberships.dto.request.DowngradeRequest;
import com.firstclub.subscriptions.memberships.dto.request.SubscribeRequest;
import com.firstclub.subscriptions.memberships.dto.request.SwitchPlanRequest;
import com.firstclub.subscriptions.memberships.dto.request.UpgradeRequest;
import com.firstclub.subscriptions.memberships.entity.MembershipPlan;
import com.firstclub.subscriptions.memberships.entity.MembershipTier;
import com.firstclub.subscriptions.memberships.entity.Subscription;
import com.firstclub.subscriptions.memberships.entity.User;
import com.firstclub.subscriptions.memberships.entity.UserMembershipStanding;
import com.firstclub.subscriptions.memberships.enums.SubscriptionStatus;
import com.firstclub.subscriptions.memberships.exception.ResourceNotFoundException;
import com.firstclub.subscriptions.memberships.exception.SubscriptionConflictException;
import com.firstclub.subscriptions.memberships.service.PricingService;
import com.firstclub.subscriptions.memberships.service.SubscriptionService;
import com.firstclub.subscriptions.memberships.service.SubscriptionStateMachine;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class SubscriptionServiceImpl implements SubscriptionService {

    private final UserBuilder userBuilder;
    private final PlanBuilder planBuilder;
    private final TierBuilder tierBuilder;
    private final StandingBuilder standingBuilder;
    private final SubscriptionBuilder subscriptionBuilder;
    private final PricingService pricingService;
    private final SubscriptionStateMachine stateMachine;

    public SubscriptionServiceImpl(final UserBuilder userBuilder,
                                   final PlanBuilder planBuilder,
                                   final TierBuilder tierBuilder,
                                   final StandingBuilder standingBuilder,
                                   final SubscriptionBuilder subscriptionBuilder,
                                   final PricingService pricingService,
                                   final SubscriptionStateMachine stateMachine) {
        this.userBuilder = userBuilder;
        this.planBuilder = planBuilder;
        this.tierBuilder = tierBuilder;
        this.standingBuilder = standingBuilder;
        this.subscriptionBuilder = subscriptionBuilder;
        this.pricingService = pricingService;
        this.stateMachine = stateMachine;
    }

    @Override
    @Transactional
    public SubscriptionBO subscribe(final SubscribeRequest request) {
        final User user = userBuilder.requireUser(request.getUserId());
        final MembershipPlan plan = planBuilder.requirePlan(request.getPlanType());
        final MembershipTier requestedTier = tierBuilder.requireTier(request.getTierLevel());

        subscriptionBuilder.findActiveSubscription(user).ifPresent(existing -> {
            throw new SubscriptionConflictException(
                    "User already has an active subscription. Use upgrade or switch instead.");
        });

        final UserMembershipStanding standing = standingBuilder.findOrCreate(user);
        final MembershipTier earnedFloor = standing.getEarnedTierFloor();

        if (requestedTier.getRank() < earnedFloor.getRank()) {
            throw new SubscriptionConflictException(
                    "Cannot subscribe to " + requestedTier.getTierLevel()
                            + " which is below earned standing " + earnedFloor.getTierLevel());
        }

        final BigDecimal price = pricingService.resolvePrice(plan, requestedTier, earnedFloor);
        final Subscription subscription =
                subscriptionBuilder.buildActiveSubscription(user, plan, requestedTier, price);
        return subscriptionBuilder.toBO(subscriptionBuilder.save(subscription));
    }

    @Override
    @Transactional(readOnly = true)
    public CurrentMembershipBO getCurrentMembership(final Long userId) {
        final User user = userBuilder.requireUser(userId);
        final SubscriptionBO active = subscriptionBuilder.findActiveSubscription(user)
                .map(subscriptionBuilder::toBOWithExpiryView).orElse(null);
        final SubscriptionBO scheduled = subscriptionBuilder.findScheduledSubscription(user)
                .map(subscriptionBuilder::toBO).orElse(null);
        return CurrentMembershipBO.builder().active(active).scheduled(scheduled).build();
    }

    @Override
    @Transactional
    public SubscriptionBO upgrade(final UpgradeRequest request) {
        final User user = userBuilder.requireUser(request.getUserId());
        final MembershipTier targetTier = tierBuilder.requireTier(request.getTierLevel());
        final Subscription active = requireActive(user);

        if (targetTier.getRank() <= active.getCurrentTier().getRank()) {
            throw new SubscriptionConflictException(
                    "Upgrade target must be a higher tier than the current tier "
                            + active.getCurrentTier().getTierLevel());
        }

        // Manual upgrade: price by rule C against the earned floor; floor is NOT raised.
        final UserMembershipStanding standing = standingBuilder.findOrCreate(user);
        final BigDecimal price =
                pricingService.resolvePrice(active.getPlan(), targetTier, standing.getEarnedTierFloor());

        active.setCurrentTier(targetTier);
        active.setPricePaid(price);
        return subscriptionBuilder.toBO(subscriptionBuilder.save(active));
    }

    @Override
    @Transactional
    public SubscriptionBO downgrade(final DowngradeRequest request) {
        final User user = userBuilder.requireUser(request.getUserId());
        final MembershipTier targetTier = tierBuilder.requireTier(request.getTierLevel());
        final Subscription active = requireActive(user);

        if (targetTier.getRank() >= active.getCurrentTier().getRank()) {
            throw new SubscriptionConflictException(
                    "Downgrade target must be a lower tier than the current tier "
                            + active.getCurrentTier().getTierLevel());
        }

        // Floor guard: cannot drop below the earned floor.
        final UserMembershipStanding standing = standingBuilder.findOrCreate(user);
        final MembershipTier floor = standing.getEarnedTierFloor();
        if (targetTier.getRank() < floor.getRank()) {
            throw new SubscriptionConflictException(
                    "Cannot downgrade below earned standing " + floor.getTierLevel());
        }

        final BigDecimal price =
                pricingService.resolvePrice(active.getPlan(), targetTier, floor);
        active.setCurrentTier(targetTier);
        active.setPricePaid(price);
        return subscriptionBuilder.toBO(subscriptionBuilder.save(active));
    }

    @Override
    @Transactional
    public SubscriptionBO cancel(final CancelRequest request) {
        final User user = userBuilder.requireUser(request.getUserId());
        final Subscription active = requireActive(user);

        stateMachine.assertCanTransition(active.getStatus(), SubscriptionStatus.CANCELLED);
        active.setStatus(SubscriptionStatus.CANCELLED);
        final Subscription saved = subscriptionBuilder.save(active);

        // Cancel also drops any queued plan (a scheduled plan has no active term to follow).
        subscriptionBuilder.findScheduledSubscription(user).ifPresent(scheduled -> {
            stateMachine.assertCanTransition(scheduled.getStatus(), SubscriptionStatus.CANCELLED);
            scheduled.setStatus(SubscriptionStatus.CANCELLED);
            subscriptionBuilder.save(scheduled);
        });

        return subscriptionBuilder.toBO(saved);
    }

    @Override
    @Transactional
    public SubscriptionBO switchPlan(final SwitchPlanRequest request) {
        final User user = userBuilder.requireUser(request.getUserId());
        final MembershipPlan newPlan = planBuilder.requirePlan(request.getPlanType());
        final Subscription active = requireActive(user);

        if (active.getPlan().getPlanType() == newPlan.getPlanType()) {
            throw new SubscriptionConflictException(
                    "Already on plan " + newPlan.getPlanType() + "; choose a different plan to switch.");
        }

        // Supersede any existing scheduled plan (latest switch wins).
        subscriptionBuilder.findScheduledSubscription(user).ifPresent(existing -> {
            stateMachine.assertCanTransition(existing.getStatus(), SubscriptionStatus.CANCELLED);
            existing.setStatus(SubscriptionStatus.CANCELLED);
            subscriptionBuilder.save(existing);
        });

        // Keep the same tier; price snapshotted now via rule C against the earned floor.
        final MembershipTier currentTier = active.getCurrentTier();
        final UserMembershipStanding standing = standingBuilder.findOrCreate(user);
        final BigDecimal price =
                pricingService.resolvePrice(newPlan, currentTier, standing.getEarnedTierFloor());

        final Subscription scheduled = subscriptionBuilder.buildScheduledSubscription(
                user, newPlan, currentTier, price, active);
        return subscriptionBuilder.toBO(subscriptionBuilder.save(scheduled));
    }

    private Subscription requireActive(final User user) {
        return subscriptionBuilder.findActiveSubscription(user)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No active subscription for user " + user.getId()));
    }
}
