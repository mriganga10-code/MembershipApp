package com.firstclub.subscriptions.memberships.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import lombok.Value;

import java.math.BigDecimal;

@Value
public class UpdateStatsRequest {

    @NotNull(message = "userId is required")
    Long userId;

    @NotNull(message = "totalOrders is required")
    @PositiveOrZero(message = "totalOrders must be zero or positive")
    Integer totalOrders;

    @NotNull(message = "monthlyOrderValue is required")
    @PositiveOrZero(message = "monthlyOrderValue must be zero or positive")
    BigDecimal monthlyOrderValue;
}
