package com.healthclaim.notification_service.template;

import java.util.List;

import org.springframework.stereotype.Component;

@Component
public class TemplateResolver {

    private final List<NotificationTemplate> templates;

    public TemplateResolver(List<NotificationTemplate> templates) {
        this.templates = templates;
    }

    public NotificationTemplate resolve(String eventType) {
        return templates.stream()
                .filter(template -> template.getSupportedEventType().equals(eventType))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy template cho eventType: " + eventType));
    }
}
