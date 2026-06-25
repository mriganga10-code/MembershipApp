package com.firstclub.subscriptions.memberships.dto.response;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.Instant;

@Value
@Builder
public class SubscriptionResponse {
    Long id;
    Long userId;
    PlanResponse plan;
    TierResponse currentTier;
    String status;
    Instant startDate;
    Instant expiryDate;
    BigDecimal pricePaid;
}
