package com.firstclub.subscriptions.memberships.dao;

import com.firstclub.subscriptions.memberships.entity.Subscription;
import com.firstclub.subscriptions.memberships.entity.User;
import com.firstclub.subscriptions.memberships.enums.SubscriptionStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface SubscriptionDao extends JpaRepository<Subscription, Long> {

    Optional<Subscription> findByUserAndStatus(User user, SubscriptionStatus status);

    List<Subscription> findByStatusAndExpiryDateBefore(SubscriptionStatus status, Instant cutoff);

    Optional<Subscription> findByPreviousSubscription_IdAndStatus(Long previousSubscriptionId,
                                                                  SubscriptionStatus status);
}
