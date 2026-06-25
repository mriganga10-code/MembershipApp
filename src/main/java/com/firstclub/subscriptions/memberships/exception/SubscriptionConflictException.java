package com.firstclub.subscriptions.memberships.exception;

public class SubscriptionConflictException extends RuntimeException {
    public SubscriptionConflictException(final String message) {
        super(message);
    }
}
