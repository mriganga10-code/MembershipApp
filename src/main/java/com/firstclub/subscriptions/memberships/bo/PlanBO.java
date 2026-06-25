package com.firstclub.subscriptions.memberships.bo;

import com.firstclub.subscriptions.memberships.enums.PlanType;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;

@Value
@Builder
public class PlanBO {
    Long id;
    PlanType planType;
    int durationDays;
    BigDecimal price;
}
