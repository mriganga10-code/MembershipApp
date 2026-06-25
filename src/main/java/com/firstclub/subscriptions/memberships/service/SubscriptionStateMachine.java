package com.firstclub.subscriptions.memberships.service;

import com.firstclub.subscriptions.memberships.enums.SubscriptionStatus;
import com.firstclub.subscriptions.memberships.exception.SubscriptionConflictException;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

/**
 * Centralizes the legal subscription status transitions. Any attempt to move a
 * subscription to a status not permitted from its current status is rejected here,
 * rather than via scattered if-checks across services.
 *
 * Legal transitions:
 *   ACTIVE    -> CANCELLED (user cancels)
 *   ACTIVE    -> EXPIRED   (sweep, on expiry)
 *   SCHEDULED -> ACTIVE    (sweep, hand-off when predecessor expires)
 *   SCHEDULED -> CANCELLED (superseded by a newer switchPlan, or user cancels)
 *
 * Terminal states (CANCELLED, EXPIRED) permit no further transitions.
 */
@Component
public class SubscriptionStateMachine {

    private static final Map<SubscriptionStatus, Set<SubscriptionStatus>> ALLOWED = Map.of(
            SubscriptionStatus.ACTIVE, Set.of(SubscriptionStatus.CANCELLED, SubscriptionStatus.EXPIRED),
            SubscriptionStatus.SCHEDULED, Set.of(SubscriptionStatus.ACTIVE, SubscriptionStatus.CANCELLED),
            SubscriptionStatus.CANCELLED, Set.of(),
            SubscriptionStatus.EXPIRED, Set.of()
    );

    public boolean canTransition(final SubscriptionStatus from, final SubscriptionStatus to) {
        return ALLOWED.getOrDefault(from, Set.of()).contains(to);
    }

    public void assertCanTransition(final SubscriptionStatus from, final SubscriptionStatus to) {
        if (!canTransition(from, to)) {
            throw new SubscriptionConflictException(
                    "Illegal subscription transition: " + from + " -> " + to);
        }
    }
}
