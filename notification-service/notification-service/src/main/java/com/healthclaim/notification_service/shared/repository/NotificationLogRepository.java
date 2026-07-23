package com.healthclaim.notification_service.shared.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.healthclaim.notification_service.shared.entity.NotificationLog;

public interface NotificationLogRepository extends JpaRepository<NotificationLog, Long> {
}
