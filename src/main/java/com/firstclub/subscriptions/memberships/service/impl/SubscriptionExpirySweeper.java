package com.firstclub.subscriptions.memberships.service.impl;

import com.firstclub.subscriptions.memberships.builder.SubscriptionBuilder;
import com.firstclub.subscriptions.memberships.entity.Subscription;
import com.firstclub.subscriptions.memberships.enums.SubscriptionStatus;
import com.firstclub.subscriptions.memberships.service.SubscriptionStateMachine;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * Periodically expires ACTIVE subscriptions past their expiry date and, atomically,
 * activates any SCHEDULED subscription queued behind them (the switch-plan hand-off).
 *
 * Concurrency: each hand-off (expire old + activate queued) runs in one transaction.
 * Rows carry @Version, so a concurrent user action on the same rows causes one side to
 * fail with an optimistic-lock conflict rather than corrupting the "one ACTIVE" invariant.
 */
@Component
public class SubscriptionExpirySweeper {

    private static final Logger log = LoggerFactory.getLogger(SubscriptionExpirySweeper.class);

    private final SubscriptionBuilder subscriptionBuilder;
    private final SubscriptionStateMachine stateMachine;

    public SubscriptionExpirySweeper(final SubscriptionBuilder subscriptionBuilder,
                                     final SubscriptionStateMachine stateMachine) {
        this.subscriptionBuilder = subscriptionBuilder;
        this.stateMachine = stateMachine;
    }

    @Scheduled(fixedDelayString = "${membership.expiry-sweep.interval-ms:60000}")
    @Transactional
    public void sweep() {
        final Instant now = Instant.now();
        final List<Subscription> expired = subscriptionBuilder.findExpiredActive(now);
        if (expired.isEmpty()) {
            return;
        }
        log.info("Expiry sweep: processing {} expired subscription(s).", expired.size());
        for (final Subscription active : expired) {
            handOff(active);
        }
    }

    private void handOff(final Subscription active) {
        // Expire the old ACTIVE term.
        stateMachine.assertCanTransition(active.getStatus(), SubscriptionStatus.EXPIRED);
        active.setStatus(SubscriptionStatus.EXPIRED);
        subscriptionBuilder.save(active);

        // Activate the queued plan, if any.
        subscriptionBuilder.findScheduledFollowing(active.getId()).ifPresent(scheduled -> {
            stateMachine.assertCanTransition(scheduled.getStatus(), SubscriptionStatus.ACTIVE);
            scheduled.setStatus(SubscriptionStatus.ACTIVE);
            subscriptionBuilder.save(scheduled);
        });
    }
}
