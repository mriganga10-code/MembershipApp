package com.firstclub.subscriptions.memberships.dao;

import com.firstclub.subscriptions.memberships.entity.MembershipTier;
import com.firstclub.subscriptions.memberships.enums.TierLevel;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MembershipTierDao extends JpaRepository<MembershipTier, Long> {

    Optional<MembershipTier> findByTierLevel(TierLevel tierLevel);

    List<MembershipTier> findByActiveTrueOrderByRankAsc();

    List<MembershipTier> findByActiveTrueOrderByRankDesc();
}
