package com.firstclub.subscriptions.memberships.controller;

import com.firstclub.subscriptions.memberships.bo.SubscriptionBO;
import com.firstclub.subscriptions.memberships.dto.request.CancelRequest;
import com.firstclub.subscriptions.memberships.dto.request.DowngradeRequest;
import com.firstclub.subscriptions.memberships.dto.request.SubscribeRequest;
import com.firstclub.subscriptions.memberships.dto.request.SwitchPlanRequest;
import com.firstclub.subscriptions.memberships.dto.request.UpgradeRequest;
import com.firstclub.subscriptions.memberships.dto.response.CurrentMembershipResponse;
import com.firstclub.subscriptions.memberships.dto.response.SubscriptionResponse;
import com.firstclub.subscriptions.memberships.mapper.SubscriptionResponseMapper;
import com.firstclub.subscriptions.memberships.service.SubscriptionService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;
    private final SubscriptionResponseMapper responseMapper;

    public SubscriptionController(final SubscriptionService subscriptionService,
                                  final SubscriptionResponseMapper responseMapper) {
        this.subscriptionService = subscriptionService;
        this.responseMapper = responseMapper;
    }

    @PostMapping
    public ResponseEntity<SubscriptionResponse> subscribe(@Valid @RequestBody final SubscribeRequest request) {
        final SubscriptionBO bo = subscriptionService.subscribe(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseMapper.toResponse(bo));
    }

    @GetMapping("/current")
    public CurrentMembershipResponse getCurrentMembership(@RequestParam final Long userId) {
        return responseMapper.toCurrentMembershipResponse(
                subscriptionService.getCurrentMembership(userId));
    }

    @PutMapping("/upgrade")
    public SubscriptionResponse upgrade(@Valid @RequestBody final UpgradeRequest request) {
        return responseMapper.toResponse(subscriptionService.upgrade(request));
    }

    @PutMapping("/downgrade")
    public SubscriptionResponse downgrade(@Valid @RequestBody final DowngradeRequest request) {
        return responseMapper.toResponse(subscriptionService.downgrade(request));
    }

    @PutMapping("/cancel")
    public SubscriptionResponse cancel(@Valid @RequestBody final CancelRequest request) {
        return responseMapper.toResponse(subscriptionService.cancel(request));
    }

    @PutMapping("/switch-plan")
    public SubscriptionResponse switchPlan(@Valid @RequestBody final SwitchPlanRequest request) {
        return responseMapper.toResponse(subscriptionService.switchPlan(request));
    }
}
