package com.firstclub.subscriptions.memberships.builder;

import com.firstclub.subscriptions.memberships.bo.UserMembershipStandingBO;
import com.firstclub.subscriptions.memberships.dao.MembershipTierDao;
import com.firstclub.subscriptions.memberships.dao.UserMembershipStandingDao;
import com.firstclub.subscriptions.memberships.entity.MembershipTier;
import com.firstclub.subscriptions.memberships.entity.User;
import com.firstclub.subscriptions.memberships.entity.UserMembershipStanding;
import com.firstclub.subscriptions.memberships.enums.TierLevel;
import com.firstclub.subscriptions.memberships.exception.CatalogException;

import org.springframework.stereotype.Component;

@Component
public class StandingBuilder {

    private final TierBuilder tierBuilder;
    private final UserMembershipStandingDao standingDao;
    private final MembershipTierDao membershipTierDao;

    public StandingBuilder(final TierBuilder tierBuilder,
                           final UserMembershipStandingDao standingDao,
                           final MembershipTierDao membershipTierDao) {
        this.tierBuilder = tierBuilder;
        this.standingDao = standingDao;
        this.membershipTierDao = membershipTierDao;
    }

    public UserMembershipStandingBO toBO(final UserMembershipStanding standing) {
        if (standing == null) {
            return null;
        }
        return UserMembershipStandingBO.builder()
                .userId(standing.getUserId())
                .earnedTierFloor(tierBuilder.toBO(standing.getEarnedTierFloor()))
                .build();
    }

    /**
     * Returns the user's standing, creating one at the base tier (SILVER) if absent.
     * Persisted when newly created.
     */
    public UserMembershipStanding findOrCreate(final User user) {
        return standingDao.findById(user.getId())
                .orElseGet(() -> createBaseStanding(user));
    }

    /**
     * Raises the earned floor to the given tier if it is higher than the current floor.
     * Only system-driven upgrades should call this. Returns the (possibly updated) standing.
     */
    public UserMembershipStanding raiseFloorIfHigher(final User user, final MembershipTier tier) {
        final UserMembershipStanding standing = findOrCreate(user);
        if (tier.getRank() > standing.getEarnedTierFloor().getRank()) {
            standing.setEarnedTierFloor(tier);
            return standingDao.save(standing);
        }
        return standing;
    }

    private UserMembershipStanding createBaseStanding(final User user) {
        final MembershipTier baseTier = membershipTierDao.findByTierLevel(TierLevel.SILVER)
                .orElseThrow(() -> new CatalogException("Base tier SILVER not found in catalog"));
        final UserMembershipStanding standing = new UserMembershipStanding();
        standing.setUser(user);
        standing.setEarnedTierFloor(baseTier);
        return standingDao.save(standing);
    }
}
