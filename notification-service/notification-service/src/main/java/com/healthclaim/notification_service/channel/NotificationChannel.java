package com.healthclaim.notification_service.channel;

public interface NotificationChannel {

    void send(String recipient, String subject, String body);
}
