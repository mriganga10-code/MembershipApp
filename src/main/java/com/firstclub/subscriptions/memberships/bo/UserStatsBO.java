package com.firstclub.subscriptions.memberships.bo;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;

@Value
@Builder
public class UserStatsBO {
    Long userId;
    int totalOrders;
    BigDecimal monthlyOrderValue;
    String cohort;
}
