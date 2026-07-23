package com.healthclaim.claim.shared.event;

import org.springframework.context.ApplicationEvent;

public class ClaimStatusChangedApplicationEvent extends ApplicationEvent {

    private final ClaimStatusChangedEvent claimStatusChangedEvent;

    public ClaimStatusChangedApplicationEvent(Object source, ClaimStatusChangedEvent claimStatusChangedEvent) {
        super(source);
        this.claimStatusChangedEvent = claimStatusChangedEvent;
    }

    public ClaimStatusChangedEvent getClaimStatusChangedEvent() {
        return claimStatusChangedEvent;
    }
}
