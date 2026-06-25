package com.firstclub.subscriptions.memberships.dto.request;

import com.firstclub.subscriptions.memberships.enums.TierLevel;

import jakarta.validation.constraints.NotNull;

import lombok.Value;

@Value
public class DowngradeRequest {

    @NotNull(message = "userId is required")
    Long userId;

    @NotNull(message = "tierLevel is required")
    TierLevel tierLevel;
}
