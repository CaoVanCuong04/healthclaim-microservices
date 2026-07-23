package com.healthclaim.notification_service.template;

public class EmailLayoutHelper {

    public static String wrap(String headerColor, String headerTitle, String bodyContent) {
        return """
            <div style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; border: 1px solid #e0e0e0; border-radius: 8px; overflow: hidden;">
                <div style="background-color: %s; padding: 20px; text-align: center;">
                    <h2 style="color: #ffffff; margin: 0;">%s</h2>
                </div>
                <div style="padding: 24px; color: #333333; line-height: 1.6;">
                    %s
                </div>
                <div style="background-color: #f5f5f5; padding: 16px; text-align: center; font-size: 12px; color: #888888;">
                    Đây là email tự động từ hệ thống HealthClaim, vui lòng không trả lời email này.<br/>
                    Mọi thắc mắc xin liên hệ hotline hỗ trợ khách hàng.
                </div>
            </div>
            """.formatted(headerColor, headerTitle, bodyContent);
    }

    public static String formatCurrency(java.math.BigDecimal amount) {
        if (amount == null) return "0";
        return java.text.NumberFormat.getInstance(new java.util.Locale("vi", "VN")).format(amount) + " VNĐ";
    }
}
