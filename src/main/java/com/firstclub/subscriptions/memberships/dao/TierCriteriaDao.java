package com.firstclub.subscriptions.memberships.dao;

import com.firstclub.subscriptions.memberships.entity.MembershipTier;
import com.firstclub.subscriptions.memberships.entity.TierCriteria;
import com.firstclub.subscriptions.memberships.enums.CriteriaType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TierCriteriaDao extends JpaRepository<TierCriteria, Long> {

    Optional<TierCriteria> findByTierAndCriteriaType(MembershipTier tier, CriteriaType criteriaType);

    List<TierCriteria> findByTierAndActiveTrue(MembershipTier tier);
}
