package com.firstclub.subscriptions.memberships.controller;

import com.firstclub.subscriptions.memberships.dto.request.UpdateStatsRequest;
import com.firstclub.subscriptions.memberships.dto.response.CurrentMembershipResponse;
import com.firstclub.subscriptions.memberships.mapper.SubscriptionResponseMapper;
import com.firstclub.subscriptions.memberships.service.StatsService;
import com.firstclub.subscriptions.memberships.service.SubscriptionService;
import com.firstclub.subscriptions.memberships.service.TierEvaluationService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class TierEvaluationController {

    private final StatsService statsService;
    private final TierEvaluationService tierEvaluationService;
    private final SubscriptionService subscriptionService;
    private final SubscriptionResponseMapper responseMapper;

    public TierEvaluationController(final StatsService statsService,
                                    final TierEvaluationService tierEvaluationService,
                                    final SubscriptionService subscriptionService,
                                    final SubscriptionResponseMapper responseMapper) {
        this.statsService = statsService;
        this.tierEvaluationService = tierEvaluationService;
        this.subscriptionService = subscriptionService;
        this.responseMapper = responseMapper;
    }

    /**
     * Demo hook standing in for the order service: set a user's order stats.
     */
    @PostMapping("/users/stats")
    public Map<String, Object> updateStats(@Valid @RequestBody final UpdateStatsRequest request) {
        statsService.updateStats(request);
        return Map.of("userId", request.getUserId(), "updated", true);
    }

    /**
     * Triggers tier evaluation for a user; promotes them if they now qualify for a higher tier.
     */
    @PostMapping("/users/evaluate-tier")
    public CurrentMembershipResponse evaluateTier(@RequestParam final Long userId) {
        tierEvaluationService.evaluateAndPromote(userId);
        return responseMapper.toCurrentMembershipResponse(
                subscriptionService.getCurrentMembership(userId));
    }
}
