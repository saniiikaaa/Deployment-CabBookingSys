package com.notification.service;

import com.notification.model.*;
import com.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {
    
    private final NotificationRepository notificationRepository;
    private final EmailService emailService;
    private final SmsService smsService;
    
    @Transactional
    public Notification createAndSendNotification(
            Long userId,
            String recipient,
            NotificationType type,
            NotificationChannel channel,
            String subject,
            String message,
            Long rideId,
            Long driverId
    ) {
        log.info("📧 Creating notification:");
        log.info("   User ID: {}", userId);
        log.info("   Recipient: {}", recipient);
        log.info("   Type: {}", type);
        log.info("   Channel: {}", channel);
        log.info("   Subject: {}", subject);
        log.info("   Ride ID: {}", rideId);
        log.info("   Driver ID: {}", driverId);
        
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setRecipient(recipient);
        notification.setType(type);
        notification.setChannel(channel);
        notification.setSubject(subject);
        notification.setMessage(message);
        notification.setRideId(rideId);
        notification.setDriverId(driverId);
        notification.setStatus(NotificationStatus.PENDING);
        
        notification = notificationRepository.save(notification);
        log.info("✅ Notification saved to database with ID: {}", notification.getId());
        
        boolean sent = sendNotification(notification);
        
        if (sent) {
            notification.setStatus(NotificationStatus.SENT);
            notification.setSentAt(LocalDateTime.now());
            log.info("✅ Notification marked as SENT");
        } else {
            notification.setStatus(NotificationStatus.FAILED);
            log.warn("⚠️ Notification marked as FAILED - Error: {}", notification.getErrorMessage());
        }
        
        return notificationRepository.save(notification);
    }
    
    private boolean sendNotification(Notification notification) {
        try {
            switch (notification.getChannel()) {
                case EMAIL:
                    return emailService.sendEmail(
                            notification.getRecipient(),
                            notification.getSubject(),
                            notification.getMessage()
                    );
                case SMS:
                    return smsService.sendSms(
                            notification.getRecipient(),
                            notification.getMessage()
                    );
                case PUSH:
                case IN_APP:
                    log.info("Push/In-App notification not implemented yet");
                    return true;
                default:
                    return false;
            }
        } catch (Exception e) {
            log.error("Error sending notification: {}", e.getMessage());
            notification.setErrorMessage(e.getMessage());
            return false;
        }
    }
    
    public List<Notification> getUserNotifications(Long userId) {
        return notificationRepository.findByUserId(userId);
    }
    
    public List<Notification> getRideNotifications(Long rideId) {
        return notificationRepository.findByRideId(rideId);
    }
    
    @Transactional
    public void retryFailedNotifications() {
        List<Notification> failedNotifications = notificationRepository.findByStatus(NotificationStatus.FAILED);
        
        for (Notification notification : failedNotifications) {
            boolean sent = sendNotification(notification);
            if (sent) {
                notification.setStatus(NotificationStatus.SENT);
                notification.setSentAt(LocalDateTime.now());
            } else {
                notification.setStatus(NotificationStatus.RETRY);
            }
            notificationRepository.save(notification);
        }
    }
}
