package com.firstclub.subscriptions.memberships.bo;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class UserMembershipStandingBO {
    Long userId;
    TierBO earnedTierFloor;
}
