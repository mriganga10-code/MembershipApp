package com.firstclub.subscriptions.memberships.service;

import com.firstclub.subscriptions.memberships.bo.CurrentMembershipBO;
import com.firstclub.subscriptions.memberships.bo.SubscriptionBO;
import com.firstclub.subscriptions.memberships.dto.request.CancelRequest;
import com.firstclub.subscriptions.memberships.dto.request.DowngradeRequest;
import com.firstclub.subscriptions.memberships.dto.request.SubscribeRequest;
import com.firstclub.subscriptions.memberships.dto.request.SwitchPlanRequest;
import com.firstclub.subscriptions.memberships.dto.request.UpgradeRequest;

public interface SubscriptionService {

    SubscriptionBO subscribe(SubscribeRequest request);

    CurrentMembershipBO getCurrentMembership(Long userId);

    SubscriptionBO upgrade(UpgradeRequest request);

    SubscriptionBO downgrade(DowngradeRequest request);

    SubscriptionBO cancel(CancelRequest request);

    SubscriptionBO switchPlan(SwitchPlanRequest request);
}
