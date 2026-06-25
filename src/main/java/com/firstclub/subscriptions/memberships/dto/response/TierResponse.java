package com.firstclub.subscriptions.memberships.dto.response;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class TierResponse {
    Long id;
    String tierLevel;
    String name;
    int rank;
}
