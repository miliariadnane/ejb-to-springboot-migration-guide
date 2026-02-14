package com.ecommerce.listener;

import com.ecommerce.entity.Notification;
import com.ecommerce.entity.NotificationStatus;
import com.ecommerce.entity.NotificationType;
import com.ecommerce.repository.NotificationRepository;
import jakarta.jms.ConnectionFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
@Transactional
@ConditionalOnBean(ConnectionFactory.class)
@RequiredArgsConstructor
@Slf4j
public class NotificationListener {

    private final NotificationRepository notificationRepository;

    @JmsListener(destination = "notification-queue")
    public void receiveNotification(String message) {
        try {
            log.info("Received notification message: {}", message);
            processNotification(message);
        } catch (Exception e) {
            log.error("Error processing notification message", e);
        }
    }

    private void processNotification(String messageBody) {
        try {
            Notification notification = new Notification();
            notification.setCustomerId(1L);
            notification.setType(NotificationType.EMAIL);
            notification.setRecipient("customer@example.com");
            notification.setSubject("Order Confirmation");
            notification.setMessage(messageBody);
            notification.setStatus(NotificationStatus.PENDING);

            notificationRepository.save(notification);

            boolean sent = sendNotification(notification);
            
            if (sent) {
                notification.setStatus(NotificationStatus.SENT);
                notification.setSentAt(LocalDateTime.now());
                log.info("Notification sent successfully: {}", notification.getId());
            } else {
                notification.setStatus(NotificationStatus.FAILED);
                notification.setErrorMessage("Failed to send notification");
                log.warn("Failed to send notification: {}", notification.getId());
            }
            
            notificationRepository.save(notification);
            
        } catch (Exception e) {
            log.error("Error processing notification", e);
        }
    }

    private boolean sendNotification(Notification notification) {
        try {
            Thread.sleep(50);
            
            switch (notification.getType()) {
                case EMAIL:
                    return sendEmail(notification);
                case SMS:
                    return sendSMS(notification);
                case PUSH_NOTIFICATION:
                    return sendPushNotification(notification);
                default:
                    return false;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }
    
    private boolean sendEmail(Notification notification) {
        log.info("Sending email to: {}", notification.getRecipient());
        log.info("Subject: {}", notification.getSubject());
        log.info("Body: {}", notification.getMessage());
        return true;
    }
    
    private boolean sendSMS(Notification notification) {
        log.info("Sending SMS to: {}", notification.getRecipient());
        log.info("Message: {}", notification.getMessage());
        return true;
    }
    
    private boolean sendPushNotification(Notification notification) {
        log.info("Sending push notification to: {}", notification.getRecipient());
        log.info("Message: {}", notification.getMessage());
        return true;
    }
}
