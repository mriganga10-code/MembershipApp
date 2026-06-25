package com.firstclub.subscriptions.memberships.dto.request;

import com.firstclub.subscriptions.memberships.enums.PlanType;

import jakarta.validation.constraints.NotNull;

import lombok.Value;

@Value
public class SwitchPlanRequest {

    @NotNull(message = "userId is required")
    Long userId;

    @NotNull(message = "planType is required")
    PlanType planType;
}
