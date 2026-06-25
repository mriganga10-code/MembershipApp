package com.firstclub.subscriptions.memberships.service.impl;

import com.firstclub.subscriptions.memberships.builder.UserBuilder;
import com.firstclub.subscriptions.memberships.builder.UserStatsBuilder;
import com.firstclub.subscriptions.memberships.dto.request.UpdateStatsRequest;
import com.firstclub.subscriptions.memberships.entity.User;
import com.firstclub.subscriptions.memberships.service.StatsService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StatsServiceImpl implements StatsService {

    private final UserBuilder userBuilder;
    private final UserStatsBuilder userStatsBuilder;

    public StatsServiceImpl(final UserBuilder userBuilder, final UserStatsBuilder userStatsBuilder) {
        this.userBuilder = userBuilder;
        this.userStatsBuilder = userStatsBuilder;
    }

    @Override
    @Transactional
    public void updateStats(final UpdateStatsRequest request) {
        final User user = userBuilder.requireUser(request.getUserId());
        userStatsBuilder.upsertStats(user, request.getTotalOrders(), request.getMonthlyOrderValue());
    }
}
