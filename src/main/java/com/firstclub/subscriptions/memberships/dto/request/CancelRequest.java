package com.firstclub.subscriptions.memberships.dto.request;

import jakarta.validation.constraints.NotNull;

import lombok.Value;

@Value
public class CancelRequest {

    @NotNull(message = "userId is required")
    Long userId;
}
