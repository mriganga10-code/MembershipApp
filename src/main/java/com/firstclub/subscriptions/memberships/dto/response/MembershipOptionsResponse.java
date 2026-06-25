package com.firstclub.subscriptions.memberships.dto.response;

import lombok.Builder;
import lombok.Value;

import java.util.List;

@Value
@Builder
public class MembershipOptionsResponse {
    List<PlanResponse> plans;
    List<TierResponse> tiers;
}
