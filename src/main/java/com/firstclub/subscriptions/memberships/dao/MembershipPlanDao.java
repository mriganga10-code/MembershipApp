package com.firstclub.subscriptions.memberships.dao;

import com.firstclub.subscriptions.memberships.entity.MembershipPlan;
import com.firstclub.subscriptions.memberships.enums.PlanType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MembershipPlanDao extends JpaRepository<MembershipPlan, Long> {

    Optional<MembershipPlan> findByPlanType(PlanType planType);

    List<MembershipPlan> findByActiveTrueOrderByPriceAsc();
}
