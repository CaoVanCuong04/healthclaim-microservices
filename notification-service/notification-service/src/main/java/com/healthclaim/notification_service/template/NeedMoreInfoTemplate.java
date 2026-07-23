package com.healthclaim.notification_service.template;

import org.springframework.stereotype.Component;

import tools.jackson.databind.JsonNode;

@Component
public class NeedMoreInfoTemplate implements NotificationTemplate {

    @Override
    public String getSubject(String claimCode, JsonNode eventData) {
        return "Yêu cầu bổ sung hồ sơ " + claimCode;
    }

    @Override
    public String getBody(String claimCode, JsonNode eventData) {
        String customerName = eventData.path("customerName").asString("Quý khách");
        String additionalNote = eventData.path("additionalNote").asString("");

        StringBuilder content = new StringBuilder()
                .append("Kính gửi <b>").append(customerName).append("</b>,<br/><br/>")
                .append("Hồ sơ bồi thường <b>").append(claimCode)
                .append("</b> của quý khách cần được bổ sung thêm chứng từ sau:<br/>")
                .append("<ul>").append(buildDocumentsHtml(eventData.path("requiredDocuments"))).append("</ul>");

        if (!additionalNote.isBlank()) {
            content.append("<br/><b>Ghi chú:</b> ").append(additionalNote);
        }

        content.append("<br/><br/>Vui lòng bổ sung chứng từ trong thời gian sớm nhất để hồ sơ được xử lý tiếp.");

        return EmailLayoutHelper.wrap("#ef6c00", "Cần bổ sung chứng từ", content.toString());
    }

    @Override
    public String getSupportedEventType() {
        return "NEED_MORE_INFO";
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
