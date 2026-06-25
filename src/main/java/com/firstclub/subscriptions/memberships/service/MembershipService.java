package com.firstclub.subscriptions.memberships.service;

import com.firstclub.subscriptions.memberships.bo.PlanBO;
import com.firstclub.subscriptions.memberships.bo.TierBO;

import java.util.List;

public interface MembershipService {
    List<PlanBO> getActivePlans();
    List<TierBO> getActiveTiers();
}
