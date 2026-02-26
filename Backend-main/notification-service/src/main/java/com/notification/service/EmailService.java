package com.notification.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {
    
    private final JavaMailSender mailSender;
    
    @Value("${email.mock.enabled:true}")
    private boolean mockEmailEnabled;
    
    public boolean sendEmail(String to, String subject, String body) {
        // Mock mode for development - just log instead of sending
        if (mockEmailEnabled) {
            log.info("📧 [MOCK EMAIL] Email would be sent:");
            log.info("   To: {}", to);
            log.info("   Subject: {}", subject);
            log.info("   Body: {}", body);
            log.info("✅ Mock email logged successfully (no actual email sent)");
            return true;
        }
        
        // Real email sending
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            message.setFrom("noreply@cabbooking.com");
            
            mailSender.send(message);
            log.info("✅ Email sent successfully to: {}", to);
            return true;
        } catch (Exception e) {
            log.error("❌ Failed to send email to: {}. Error: {}", to, e.getMessage());
            return false;
        }
    }
}
