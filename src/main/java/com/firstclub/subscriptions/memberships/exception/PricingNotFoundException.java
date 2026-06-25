package com.firstclub.subscriptions.memberships.exception;

public class PricingNotFoundException extends RuntimeException {
    public PricingNotFoundException(final String message) {
        super(message);
    }
}
