package com.healthclaim.notification_service.template;

import tools.jackson.databind.JsonNode;

public interface NotificationTemplate {

    String getSubject(String claimCode, JsonNode eventData);

    String getBody(String claimCode, JsonNode eventData);

    String getSupportedEventType();
}
