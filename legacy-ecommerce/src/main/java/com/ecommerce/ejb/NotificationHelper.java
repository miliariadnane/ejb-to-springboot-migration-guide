package com.ecommerce.ejb;
import com.ecommerce.dao.NotificationDAO;
import com.ecommerce.entity.Notification;
import com.ecommerce.entity.NotificationStatus;
import com.ecommerce.entity.NotificationType;
import javax.ejb.EJB;
import javax.ejb.Stateless;

@Stateless
public class NotificationHelper {

    @EJB
    private NotificationDAO notificationDAO;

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
        return notificationDAO.create(notification);
    }
}
