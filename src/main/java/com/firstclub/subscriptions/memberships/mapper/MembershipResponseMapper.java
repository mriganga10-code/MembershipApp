package com.firstclub.subscriptions.memberships.mapper;

import com.firstclub.subscriptions.memberships.bo.PlanBO;
import com.firstclub.subscriptions.memberships.bo.TierBO;
import com.firstclub.subscriptions.memberships.dto.response.MembershipOptionsResponse;
import com.firstclub.subscriptions.memberships.dto.response.PlanResponse;
import com.firstclub.subscriptions.memberships.dto.response.TierResponse;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MembershipResponseMapper {

    public PlanResponse toResponse(final PlanBO bo) {
        if (bo == null) {
            return null;
        }
        return PlanResponse.builder()
                .id(bo.getId())
                .planType(bo.getPlanType().name())
                .durationDays(bo.getDurationDays())
                .price(bo.getPrice())
                .build();
    }

    public TierResponse toResponse(final TierBO bo) {
        if (bo == null) {
            return null;
        }
        return TierResponse.builder()
                .id(bo.getId())
                .tierLevel(bo.getTierLevel().name())
                .name(bo.getName())
                .rank(bo.getRank())
                .build();
    }

    public MembershipOptionsResponse toMembershipOptions(final List<PlanBO> plans,
                                                         final List<TierBO> tiers) {
        return MembershipOptionsResponse.builder()
                .plans(plans.stream().map(this::toResponse).toList())
                .tiers(tiers.stream().map(this::toResponse).toList())
                .build();
    }
}
