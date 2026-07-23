# HealthClaim

HealthClaim là hệ thống quản lý bồi thường bảo hiểm sức khỏe theo kiến trúc microservice: tra cứu hợp đồng, nộp hồ sơ bồi thường kèm chứng từ, xét duyệt (duyệt/từ chối/yêu cầu bổ sung), và tự động gửi email thông báo cho khách hàng theo từng bước của vòng đời hồ sơ.

## Kiến trúc

Hệ thống gồm 3 service Spring Boot độc lập, mỗi service có database MySQL riêng:

- **policy-service** (port `3006`, DB `policy_db`) — quản lý hợp đồng bảo hiểm, khách hàng, quyền lợi. Expose REST API để tra cứu hợp đồng và cộng dồn hạn mức đã dùng.
- **claim-service** (port `3007`, DB `claim_db`) — nghiệp vụ lõi: nộp hồ sơ, xét duyệt, xem chi tiết, upload chứng từ lên Cloudinary. Gọi đồng bộ sang policy-service qua REST, và phát sự kiện bất đồng bộ qua Kafka mỗi khi trạng thái hồ sơ thay đổi.
- **notification-service** (port `3009`, DB `notification_db`) — lắng nghe sự kiện Kafka từ claim-service, dựng nội dung email theo template tương ứng và gửi qua SMTP (Brevo).

Giao tiếp:
- **REST đồng bộ**: claim-service gọi policy-service qua `RestTemplate` (`PolicyServiceClient`) — `GET /api/v1/policies/search` khi nộp hồ sơ để lấy thông tin hợp đồng/khách hàng, và `PATCH /api/v1/policies/{policyNumber}/used-amount` khi duyệt hồ sơ để cộng dồn số tiền đã chi trả vào hạn mức hợp đồng.
- **Kafka bất đồng bộ**: claim-service publish sự kiện `ClaimStatusChangedEvent` (topic `claim-status-events`) sau khi transaction commit (`@TransactionalEventListener(AFTER_COMMIT)`) mỗi khi hồ sơ chuyển trạng thái (approve/reject/request-more-info) hoặc khi job nhắc bổ sung chứng từ chạy. notification-service consume topic này (`@KafkaListener`), chọn template theo `eventType` và gửi email, đồng thời ghi log kết quả gửi vào `notification_db`.

```
                 REST (search, patch used-amount)
   ┌──────────────┐ <───────────────────────────── ┌──────────────┐
   │ policy-service│                                │ claim-service │
   │  (MySQL 3306) │ ─────────────────────────────> │  (MySQL 3307) │
   └──────────────┘                                 └──────┬───────┘
                                                             │ publish
                                                             │ ClaimStatusChangedEvent
                                                             ▼
                                                     ┌───────────────┐
                                                     │     Kafka      │
                                                     │ claim-status-  │
                                                     │    events      │
                                                     └───────┬───────┘
                                                             │ consume
                                                             ▼
                                                   ┌──────────────────┐
                                                   │ notification-svc │
                                                   │   (MySQL 3308)   │
                                                   └────────┬─────────┘
                                                             │ SMTP
                                                             ▼
                                                     Brevo → Email khách hàng

claim-service cũng gọi Cloudinary (REST) để upload file chứng từ khi nộp hồ sơ.
```

## Công nghệ sử dụng

Cả 3 service dùng Java 21, Spring Boot (Maven, `spring-boot-starter-parent`), Lombok, MySQL (`mysql-connector-j`).

| Service | Spring Boot | Thành phần chính |
|---|---|---|
| policy-service | 4.0.7 | `spring-boot-starter-data-jpa`, `spring-boot-starter-webmvc`, `spring-boot-starter-validation` |
| claim-service | 4.0.7 | `spring-boot-starter-data-jpa`, `spring-boot-starter-webmvc`, `spring-boot-starter-validation`, `spring-kafka`, `cloudinary-http44` (upload chứng từ), `httpclient5`, `jackson-databind` + `jackson-datatype-jsr310` |
| notification-service | 4.1.0 | `spring-boot-starter-data-jpa`, `spring-boot-starter-webmvc`, `spring-boot-starter-kafka`, `spring-boot-starter-mail`, `spring-boot-starter-validation` |

Hạ tầng chạy nền (`infra/docker-compose.yml`): **Apache Kafka** (KRaft mode, không cần Zookeeper) + **Kafka UI**, **MySQL 8.0** cho notification-db (policy-db/claim-db chạy MySQL riêng tương ứng theo cấu hình từng service).

## Tính năng chính

- **Vòng đời hồ sơ bồi thường (state machine)**: `SUBMITTED → UNDER_REVIEW` (tự động ngay sau khi nộp) → `APPROVED` / `REJECTED` / `NEED_MORE_INFO` (do reviewer quyết định) → `PAID`. Mỗi lần chuyển trạng thái đều được ghi vào `claim_history` (from/to status, người thay đổi, lý do, thời điểm).
- **Thông báo hướng sự kiện (event-driven notification)**: claim-service không gọi trực tiếp notification-service — mọi thay đổi trạng thái hồ sơ (duyệt, từ chối, yêu cầu bổ sung, nhắc bổ sung) được publish thành sự kiện Kafka; notification-service tự chọn template phù hợp theo `eventType` và gửi email, tách rời hoàn toàn 2 service.
- **Job quét nhắc bổ sung chứng từ (scheduled reminder)**: `SupplementReminderJob` chạy cron hằng ngày (8h sáng), quét các hồ sơ đang ở trạng thái `NEED_MORE_INFO` quá 5 ngày chưa có phản hồi, gửi nhắc tối đa 3 lần/hồ sơ, mỗi lần nhắc đều publish sự kiện Kafka và ghi `claim_reminder_log`.
- **Phát hiện gian lận theo luật (rule-based fraud detection)**: `FraudCheckService` gắn cờ nghi vấn (không chặn nộp hồ sơ) khi khách hàng nộp từ 3 hồ sơ trở lên trong 30 ngày gần đây, hoặc khi sự cố xảy ra chỉ trong vòng 30 ngày kể từ ngày hợp đồng có hiệu lực.

## Hướng dẫn chạy local

**1. Chạy hạ tầng nền (Kafka + Kafka UI + MySQL cho notification-service):**

```bash
cd infra
docker-compose up -d
```

policy_db (port 3306) và claim_db (port 3307) cần MySQL server chạy riêng (không nằm trong `docker-compose.yml` hiện tại) — tạo database tương ứng trước khi chạy service.

**2. Cấu hình biến môi trường:**

```bash
cp .env.example .env
```

Điền giá trị thật vào `.env`: thông tin kết nối MySQL của từng service, Cloudinary API key/secret (dùng cho upload chứng từ ở claim-service), SMTP credentials của Brevo (dùng gửi email ở notification-service). Nạp các biến này vào môi trường trước khi chạy từng service (ví dụ dùng `direnv`, IDE run configuration, hoặc export thủ công).

**3. Chạy 3 service (mỗi service một terminal riêng):**

```bash
cd policy-service && ./mvnw spring-boot:run
cd claim-service/claim-service && ./mvnw spring-boot:run
cd notification-service/notification-service && ./mvnw spring-boot:run
```

**4. Test API qua Postman:**

- policy-service: `http://localhost:3006/api/v1/policies/search?q=...&incidentDate=YYYY-MM-DD`
- claim-service: `http://localhost:3007/api/v1/claims` (nộp hồ sơ, multipart), `.../{claimCode}` (chi tiết), `.../{claimCode}/approve|reject|request-more-info` (xét duyệt), `http://localhost:3007/api/v1/attachments/upload` (upload chứng từ)
- Sau khi duyệt/từ chối/yêu cầu bổ sung, kiểm tra email nhận được (gửi qua Brevo) và bản ghi trong bảng `notification_log` của notification_db.

## Cấu trúc thư mục

```
HopDongBTBaoHiem/
├── policy-service/                    # Service quản lý hợp đồng bảo hiểm
│   └── src/main/java/com/healthclaim/policy/
├── claim-service/claim-service/       # Service nghiệp vụ bồi thường (lõi hệ thống)
│   └── src/main/java/com/healthclaim/claim/
├── notification-service/notification-service/  # Service gửi email thông báo
│   └── src/main/java/com/healthclaim/notification_service/
├── frontend/                          # Mockup giao diện
├── infra/
│   └── docker-compose.yml             # Kafka, Kafka UI, MySQL (notification-db)
├── .env.example                       # Mẫu biến môi trường (secrets)
└── README.md
```


