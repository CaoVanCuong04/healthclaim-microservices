package com.healthclaim.notification_service.template;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

import tools.jackson.databind.JsonNode;

@Component
public class ApprovedTemplate implements NotificationTemplate {

    @Override
    public String getSubject(String claimCode, JsonNode eventData) {
        return "Hồ sơ " + claimCode + " đã được duyệt bồi thường";
    }

    @Override
    public String getBody(String claimCode, JsonNode eventData) {
        String customerName = eventData.path("customerName").asString("Quý khách");
        BigDecimal approvedAmount = parseAmount(eventData.get("approvedAmount"));
        String bankName = orDefault(eventData.path("bankName").asString(null));
        String bankAccountNumber = orDefault(eventData.path("bankAccountNumber").asString(null));
        String bankAccountHolder = orDefault(eventData.path("bankAccountHolder").asString(null));

        String content = "Kính gửi <b>" + customerName + "</b>,<br/><br/>"
                + "Hồ sơ bồi thường <b>" + claimCode + "</b> của quý khách đã được duyệt.<br/><br/>"
                + "Số tiền được chi trả: <b style='color:#2e7d32; font-size:18px;'>"
                + EmailLayoutHelper.formatCurrency(approvedAmount) + "</b>"
                + "<br/><br/><div style='background-color:#f0f7f0; border-left:4px solid #2e7d32; padding:12px 16px; margin:12px 0;'>"
                + "<b>Thông tin chuyển khoản:</b><br/>"
                + "Ngân hàng: " + bankName + "<br/>"
                + "Số tài khoản: " + bankAccountNumber + "<br/>"
                + "Chủ tài khoản: " + bankAccountHolder
                + "</div>"
                + "Số tiền sẽ được chuyển vào tài khoản ngân hàng quý khách đã đăng ký trong vòng 5-7 ngày làm việc.<br/><br/>"
                + "Trân trọng cảm ơn quý khách đã tin tưởng sử dụng dịch vụ.";

        return EmailLayoutHelper.wrap("#2e7d32", "Hồ sơ đã được duyệt", content);
    }

    @Override
    public String getSupportedEventType() {
        return "APPROVED";
    }

    private String orDefault(String value) {
        return (value == null || value.isBlank()) ? "Không có thông tin" : value;
    }

    private BigDecimal parseAmount(JsonNode amountNode) {
        if (amountNode == null || amountNode.isNull()) {
            return null;
        }
        String raw = amountNode.asString(null);
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(raw);
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
