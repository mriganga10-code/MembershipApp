package com.firstclub.subscriptions.memberships.mapper;

import com.firstclub.subscriptions.memberships.bo.CurrentMembershipBO;
import com.firstclub.subscriptions.memberships.bo.SubscriptionBO;
import com.firstclub.subscriptions.memberships.dto.response.CurrentMembershipResponse;
import com.firstclub.subscriptions.memberships.dto.response.SubscriptionResponse;

import org.springframework.stereotype.Component;

@Component
public class SubscriptionResponseMapper {

    private final MembershipResponseMapper membershipResponseMapper;

    public SubscriptionResponseMapper(final MembershipResponseMapper membershipResponseMapper) {
        this.membershipResponseMapper = membershipResponseMapper;
    }

    public SubscriptionResponse toResponse(final SubscriptionBO bo) {
        if (bo == null) {
            return null;
        }
        return SubscriptionResponse.builder()
                .id(bo.getId())
                .userId(bo.getUserId())
                .plan(membershipResponseMapper.toResponse(bo.getPlan()))
                .currentTier(membershipResponseMapper.toResponse(bo.getCurrentTier()))
                .status(bo.getStatus().name())
                .startDate(bo.getStartDate())
                .expiryDate(bo.getExpiryDate())
                .pricePaid(bo.getPricePaid())
                .build();
    }

    public CurrentMembershipResponse toCurrentMembershipResponse(final CurrentMembershipBO bo) {
        return CurrentMembershipResponse.builder()
                .active(toResponse(bo.getActive()))
                .scheduled(toResponse(bo.getScheduled()))
                .build();
    }
}
