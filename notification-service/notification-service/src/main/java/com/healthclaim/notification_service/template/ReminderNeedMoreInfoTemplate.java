package com.healthclaim.notification_service.template;

import org.springframework.stereotype.Component;

import tools.jackson.databind.JsonNode;

@Component
public class ReminderNeedMoreInfoTemplate implements NotificationTemplate {

    @Override
    public String getSubject(String claimCode, JsonNode eventData) {
        return "Nhắc nhở: Hồ sơ " + claimCode + " vẫn đang chờ bổ sung chứng từ";
    }

    @Override
    public String getBody(String claimCode, JsonNode eventData) {
        String customerName = eventData.path("customerName").asString("Quý khách");
        String additionalNote = eventData.path("additionalNote").asString("");
        JsonNode reminderCountNode = eventData.path("reminderCount");

        StringBuilder content = new StringBuilder()
                .append("Kính gửi <b>").append(customerName).append("</b>,<br/><br/>")
                .append("Hồ sơ bồi thường <b>").append(claimCode)
                .append("</b> của quý khách vẫn đang chờ bổ sung chứng từ sau");

        if (!reminderCountNode.isMissingNode() && !reminderCountNode.isNull()) {
            content.append(" (nhắc lần ").append(reminderCountNode.asString("")).append(")");
        }

        content.append(":<br/>")
                .append("<ul>").append(buildDocumentsHtml(eventData.path("requiredDocuments"))).append("</ul>");

        if (!additionalNote.isBlank()) {
            content.append("<br/><b>Ghi chú:</b> ").append(additionalNote);
        }

        content.append("<br/><br/>Vui lòng bổ sung chứng từ sớm để hồ sơ được tiếp tục xử lý.");

        return EmailLayoutHelper.wrap("#ef6c00", "Nhắc nhở bổ sung chứng từ", content.toString());
    }

    @Override
    public String getSupportedEventType() {
        return "REMINDER_NEED_MORE_INFO";
    }

    private String buildDocumentsHtml(JsonNode requiredDocuments) {
        if (!requiredDocuments.isArray() || requiredDocuments.isEmpty()) {
            return "<li>Không có</li>";
        }

        StringBuilder html = new StringBuilder();
        requiredDocuments.forEach(doc -> html.append("<li>").append(doc.asString("")).append("</li>"));
        return html.toString();
    }
}
