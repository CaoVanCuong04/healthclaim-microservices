package com.healthclaim.notification_service;

import java.time.LocalDateTime;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.healthclaim.notification_service.channel.NotificationChannel;
import com.healthclaim.notification_service.shared.entity.NotificationLog;
import com.healthclaim.notification_service.shared.repository.NotificationLogRepository;
import com.healthclaim.notification_service.template.NotificationTemplate;
import com.healthclaim.notification_service.template.TemplateResolver;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Component
public class ClaimEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(ClaimEventConsumer.class);

    private final NotificationLogRepository notificationLogRepository;
    private final ObjectMapper objectMapper;
    private final TemplateResolver templateResolver;
    private final NotificationChannel notificationChannel;

    public ClaimEventConsumer(NotificationLogRepository notificationLogRepository,
            ObjectMapper objectMapper,
            TemplateResolver templateResolver,
            NotificationChannel notificationChannel) {
        this.notificationLogRepository = notificationLogRepository;
        this.objectMapper = objectMapper;
        this.templateResolver = templateResolver;
        this.notificationChannel = notificationChannel;
    }

    @KafkaListener(topics = "claim-status-events", groupId = "notification-service-group")
    public void consume(ConsumerRecord<String, String> record) {
        log.info("Nhận được event từ Kafka - Key: {}, Value: {}", record.key(), record.value());

        try {
            JsonNode node = objectMapper.readTree(record.value());
            String claimCode = node.path("claimCode").asString(null);
            String eventType = node.path("eventType").asString(null);
            String customerEmail = node.path("customerEmail").asString(null);
            String customerName = node.path("customerName").asString(null);

            NotificationTemplate template;
            try {
                template = templateResolver.resolve(eventType);
            } catch (IllegalArgumentException ex) {
                log.warn("Không tìm thấy template phù hợp cho eventType: {}", eventType);
                return;
            }

            log.debug("Xử lý event {} cho hồ sơ {} - khách hàng {} <{}>", eventType, claimCode, customerName,
                    customerEmail);

            String subject = template.getSubject(claimCode, node);
            String body = template.getBody(claimCode, node);

            NotificationLog.NotificationLogBuilder logBuilder = NotificationLog.builder()
                    .claimCode(claimCode)
                    .eventType(eventType)
                    .channel("EMAIL")
                    .recipient(customerEmail)
                    .subject(subject)
                    .body(body)
                    .retryCount(0)
                    .createdAt(LocalDateTime.now());

            try {
                notificationChannel.send(customerEmail, subject, body);
                notificationLogRepository.save(logBuilder
                        .status("SENT")
                        .sentAt(LocalDateTime.now())
                        .build());
            } catch (Exception sendEx) {
                log.error("Gửi email thất bại cho hồ sơ {}: {}", claimCode, sendEx.getMessage(), sendEx);
                notificationLogRepository.save(logBuilder
                        .status("FAILED")
                        .errorMessage(sendEx.getMessage())
                        .sentAt(null)
                        .build());
            }
        } catch (Exception ex) {
            log.error("Lỗi khi xử lý event từ Kafka: {}", record.value(), ex);
        }
    }
}
