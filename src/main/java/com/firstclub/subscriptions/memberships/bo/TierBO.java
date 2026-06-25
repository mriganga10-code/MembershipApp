package com.firstclub.subscriptions.memberships.bo;

import com.firstclub.subscriptions.memberships.enums.TierLevel;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class TierBO {
    Long id;
    TierLevel tierLevel;
    String name;
    int rank;
}
