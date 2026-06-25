package com.firstclub.subscriptions.memberships.builder;

import com.firstclub.subscriptions.memberships.bo.UserStatsBO;
import com.firstclub.subscriptions.memberships.dao.UserStatsDao;
import com.firstclub.subscriptions.memberships.entity.User;
import com.firstclub.subscriptions.memberships.entity.UserStats;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class UserStatsBuilder {

    private final UserStatsDao userStatsDao;

    public UserStatsBuilder(final UserStatsDao userStatsDao) {
        this.userStatsDao = userStatsDao;
    }

    public UserStatsBO toBO(final UserStats stats, final User user) {
        if (stats == null || user == null) {
            return null;
        }
        return UserStatsBO.builder()
                .userId(stats.getUserId())
                .totalOrders(stats.getTotalOrders())
                .monthlyOrderValue(stats.getMonthlyOrderValue())
                .cohort(user.getCohort())
                .build();
    }

    /**
     * Builds the evaluation input for a user. If no stats row exists, returns a
     * zeroed view (cohort still read from the user).
     */
    public UserStatsBO getStatsForEvaluation(final User user) {
        final UserStats stats = userStatsDao.findById(user.getId()).orElse(null);
        if (stats == null) {
            return UserStatsBO.builder()
                    .userId(user.getId())
                    .totalOrders(0)
                    .monthlyOrderValue(BigDecimal.ZERO)
                    .cohort(user.getCohort())
                    .build();
        }
        return toBO(stats, user);
    }

    /**
     * Upserts a user's stats (demo hook standing in for the order service).
     */
    public UserStats upsertStats(final User user, final int totalOrders, final BigDecimal monthlyValue) {
        final UserStats stats = userStatsDao.findById(user.getId()).orElseGet(UserStats::new);
        stats.setUser(user);
        stats.setTotalOrders(totalOrders);
        stats.setMonthlyOrderValue(monthlyValue);
        return userStatsDao.save(stats);
    }
}
