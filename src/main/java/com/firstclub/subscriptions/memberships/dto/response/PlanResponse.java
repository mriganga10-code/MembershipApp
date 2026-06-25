package com.firstclub.subscriptions.memberships.dto.response;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;

@Value
@Builder
public class PlanResponse {
    Long id;
    String planType;
    int durationDays;
    BigDecimal price;
}
