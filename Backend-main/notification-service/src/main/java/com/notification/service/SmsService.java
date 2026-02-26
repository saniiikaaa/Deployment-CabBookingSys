package com.notification.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class SmsService {
    
    @Value("${sms.enabled:false}")
    private boolean smsEnabled;
    
    @Value("${sms.provider:twilio}")
    private String smsProvider;
    
    public boolean sendSms(String phoneNumber, String message) {
        if (!smsEnabled) {
            log.info("SMS service is disabled. Would send SMS to: {} with message: {}", phoneNumber, message);
            return true;
        }
        
        try {
            // TODO: Integrate with actual SMS provider (Twilio, AWS SNS, etc.)
            log.info("Sending SMS via {} to: {}", smsProvider, phoneNumber);
            log.info("SMS Message: {}", message);
            
            // Simulated success
            return true;
        } catch (Exception e) {
            log.error("Failed to send SMS to: {}. Error: {}", phoneNumber, e.getMessage());
            return false;
        }
    }
}
