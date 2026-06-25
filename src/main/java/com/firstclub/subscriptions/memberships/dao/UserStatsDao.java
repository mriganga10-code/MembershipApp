package com.firstclub.subscriptions.memberships.dao;

import com.firstclub.subscriptions.memberships.entity.UserStats;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserStatsDao extends JpaRepository<UserStats, Long> {
}
