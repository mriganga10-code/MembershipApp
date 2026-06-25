package com.firstclub.subscriptions.memberships.bo;

import com.firstclub.subscriptions.memberships.enums.SubscriptionStatus;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.Instant;

@Value
@Builder
public class SubscriptionBO {
    Long id;
    Long userId;
    PlanBO plan;
    TierBO currentTier;
    SubscriptionStatus status;
    Instant startDate;
    Instant expiryDate;
    BigDecimal pricePaid;
}
