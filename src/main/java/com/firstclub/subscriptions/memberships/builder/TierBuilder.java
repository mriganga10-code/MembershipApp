package com.firstclub.subscriptions.memberships.builder;

import com.firstclub.subscriptions.memberships.bo.TierBO;
import com.firstclub.subscriptions.memberships.dao.MembershipTierDao;
import com.firstclub.subscriptions.memberships.entity.MembershipTier;
import com.firstclub.subscriptions.memberships.enums.TierLevel;
import com.firstclub.subscriptions.memberships.exception.ResourceNotFoundException;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TierBuilder {

    private final MembershipTierDao membershipTierDao;

    public TierBuilder(final MembershipTierDao membershipTierDao) {
        this.membershipTierDao = membershipTierDao;
    }

    public TierBO toBO(final MembershipTier tier) {
        if (tier == null) {
            return null;
        }
        return TierBO.builder()
                .id(tier.getId())
                .tierLevel(tier.getTierLevel())
                .name(tier.getName())
                .rank(tier.getRank())
                .build();
    }

    public List<TierBO> getActiveTiers() {
        return membershipTierDao.findByActiveTrueOrderByRankAsc()
                .stream()
                .map(this::toBO)
                .toList();
    }

    public MembershipTier requireTier(final TierLevel tierLevel) {
        return membershipTierDao.findByTierLevel(tierLevel)
                .orElseThrow(() -> new ResourceNotFoundException("Tier not found: " + tierLevel));
    }

    /**
     * Active tiers ordered highest-rank first. Used by tier evaluation to find the
     * best tier a user qualifies for.
     */
    public List<MembershipTier> getActiveTiersByRankDesc() {
        return membershipTierDao.findByActiveTrueOrderByRankDesc();
    }
}
