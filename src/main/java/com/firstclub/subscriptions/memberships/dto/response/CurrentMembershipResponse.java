package com.firstclub.subscriptions.memberships.dto.response;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class CurrentMembershipResponse {
    SubscriptionResponse active;
    SubscriptionResponse scheduled;
}
