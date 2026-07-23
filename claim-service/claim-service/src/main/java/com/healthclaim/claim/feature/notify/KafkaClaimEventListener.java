package com.healthclaim.claim.feature.notify;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.healthclaim.claim.shared.event.ClaimStatusChangedApplicationEvent;
import com.healthclaim.claim.shared.event.ClaimStatusChangedEvent;

@Component
public class KafkaClaimEventListener {

    private static final String TOPIC = "claim-status-events";

    private final KafkaTemplate<String, ClaimStatusChangedEvent> kafkaTemplate;

    public KafkaClaimEventListener(KafkaTemplate<String, ClaimStatusChangedEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleClaimStatusChanged(ClaimStatusChangedApplicationEvent event) {
        ClaimStatusChangedEvent payload = event.getClaimStatusChangedEvent();
        kafkaTemplate.send(TOPIC, payload.getClaimCode(), payload);
    }
}
