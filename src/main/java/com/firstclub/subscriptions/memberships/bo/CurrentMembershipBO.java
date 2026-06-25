package com.firstclub.subscriptions.memberships.bo;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class CurrentMembershipBO {
    SubscriptionBO active;
    SubscriptionBO scheduled;
}
