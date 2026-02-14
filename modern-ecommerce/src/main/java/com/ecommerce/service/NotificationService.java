package com.ecommerce.service;

import com.ecommerce.entity.Notification;
import com.ecommerce.entity.NotificationStatus;
import com.ecommerce.entity.NotificationType;
import com.ecommerce.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@ConditionalOnBean(JmsTemplate.class)
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final JmsTemplate jmsTemplate;

    public Notification queueNotification(Long customerId, Long orderId,
                                         NotificationType type, String recipient,
                                         String subject, String message) {
        Notification notification = new Notification();
        notification.setCustomerId(customerId);
        notification.setOrderId(orderId);
        notification.setType(type);
        notification.setRecipient(recipient);
        notification.setSubject(subject);
        notification.setMessage(message);
        notification.setStatus(NotificationStatus.PENDING);
        
        notification = notificationRepository.save(notification);

        jmsTemplate.convertAndSend("notification-queue", message);
        
        return notification;
    }
}
