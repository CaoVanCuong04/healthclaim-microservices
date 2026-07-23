package com.healthclaim.notification_service.template;

import org.springframework.stereotype.Component;

import tools.jackson.databind.JsonNode;

@Component
public class RejectedTemplate implements NotificationTemplate {

    @Override
    public String getSubject(String claimCode, JsonNode eventData) {
        return "Hồ sơ " + claimCode + " không được chấp thuận";
    }

    @Override
    public String getBody(String claimCode, JsonNode eventData) {
        String customerName = eventData.path("customerName").asString("Quý khách");
        String reasonDetail = eventData.path("reasonDetail").asString("");
        String rejectionCode = eventData.path("rejectionCode").asString(null);

        String content = "Kính gửi <b>" + customerName + "</b>,<br/><br/>"
                + "Rất tiếc, hồ sơ bồi thường <b>" + claimCode + "</b> của quý khách không được chấp thuận.<br/><br/>"
                + "<b>Lý do:</b> " + translateRejectionCode(rejectionCode) + "<br/>"
                + "<b>Chi tiết:</b> " + reasonDetail + "<br/><br/>"
                + "Nếu quý khách có thắc mắc về quyết định này, vui lòng liên hệ hotline hỗ trợ để được giải đáp.";

        return EmailLayoutHelper.wrap("#c62828", "Hồ sơ không được chấp thuận", content);
    }

    @Override
    public String getSupportedEventType() {
        return "REJECTED";
    }

    private static String translateRejectionCode(String code) {
        if (code == null) {
            return "Lý do khác";
        }
        return switch (code) {
            case "OUT_OF_COVERAGE_SCOPE" -> "Ngoài phạm vi bảo hiểm của sản phẩm";
            case "POLICY_EXCLUSION" -> "Thuộc điều khoản loại trừ của hợp đồng";
            case "WAITING_PERIOD_NOT_MET" -> "Chưa hết thời gian chờ theo quy định";
            case "CLAIM_SUBMITTED_LATE" -> "Hồ sơ nộp quá thời hạn quy định";
            case "FRAUD_SUSPECTED" -> "Đang trong quá trình xác minh thông tin";
            case "SUPPLEMENT_TIMEOUT" -> "Quá thời hạn bổ sung chứng từ đã yêu cầu";
            default -> "Lý do khác";
        };
    }
}
