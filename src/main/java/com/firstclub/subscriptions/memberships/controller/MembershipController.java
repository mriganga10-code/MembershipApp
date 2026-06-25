package com.firstclub.subscriptions.memberships.controller;

import com.firstclub.subscriptions.memberships.dto.response.MembershipOptionsResponse;
import com.firstclub.subscriptions.memberships.mapper.MembershipResponseMapper;
import com.firstclub.subscriptions.memberships.service.MembershipService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class MembershipController {

    private final MembershipService membershipService;
    private final MembershipResponseMapper responseMapper;

    public MembershipController(final MembershipService membershipService,
                                final MembershipResponseMapper responseMapper) {
        this.membershipService = membershipService;
        this.responseMapper = responseMapper;
    }

    @GetMapping("/membership-options")
    public MembershipOptionsResponse getMembershipOptions() {
        return responseMapper.toMembershipOptions(
                membershipService.getActivePlans(),
                membershipService.getActiveTiers());
    }
}
