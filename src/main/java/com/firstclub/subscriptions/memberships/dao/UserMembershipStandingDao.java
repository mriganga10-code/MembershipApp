package com.firstclub.subscriptions.memberships.dao;

import com.firstclub.subscriptions.memberships.entity.UserMembershipStanding;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserMembershipStandingDao extends JpaRepository<UserMembershipStanding, Long> {
}
