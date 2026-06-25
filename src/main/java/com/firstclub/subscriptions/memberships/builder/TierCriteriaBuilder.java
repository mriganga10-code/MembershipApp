package com.firstclub.subscriptions.memberships.builder;

import com.firstclub.subscriptions.memberships.dao.TierCriteriaDao;
import com.firstclub.subscriptions.memberships.entity.MembershipTier;
import com.firstclub.subscriptions.memberships.entity.TierCriteria;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TierCriteriaBuilder {

    private final TierCriteriaDao tierCriteriaDao;

    public TierCriteriaBuilder(final TierCriteriaDao tierCriteriaDao) {
        this.tierCriteriaDao = tierCriteriaDao;
    }

    public List<TierCriteria> getActiveCriteria(final MembershipTier tier) {
        return tierCriteriaDao.findByTierAndActiveTrue(tier);
    }
}
