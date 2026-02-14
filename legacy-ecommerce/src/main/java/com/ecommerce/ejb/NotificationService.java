package com.ecommerce.ejb;
import com.ecommerce.dao.NotificationDAO;
import com.ecommerce.entity.Notification;
import com.ecommerce.entity.NotificationStatus;
import com.ecommerce.entity.NotificationType;
import javax.ejb.*;
import javax.jms.JMSException;
import javax.jms.Message;
import javax.jms.MessageListener;
import javax.jms.TextMessage;
import java.time.LocalDateTime;
import java.util.logging.Level;
import java.util.logging.Logger;

@MessageDriven(
    activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Queue"),
        @ActivationConfigProperty(propertyName = "destination", propertyValue = "java:/jms/queue/NotificationQueue"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge")
    }
)
@TransactionAttribute(TransactionAttributeType.REQUIRED)
public class NotificationService implements MessageListener {

    private static final Logger logger = Logger.getLogger(NotificationService.class.getName());

    @EJB
    private NotificationDAO notificationDAO;

    @Override
    public void onMessage(Message message) {
        try {
            if (message instanceof TextMessage) {
                TextMessage textMessage = (TextMessage) message;
                String messageBody = textMessage.getText();
                logger.info("Received notification message: " + messageBody);
                processNotification(messageBody);
            }
        } catch (JMSException e) {
            logger.log(Level.SEVERE, "Error processing JMS message", e);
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
            notificationDAO.create(notification);
            boolean sent = sendNotification(notification);
            if (sent) {
                notification.setStatus(NotificationStatus.SENT);
                notification.setSentAt(LocalDateTime.now());
                logger.info("Notification sent successfully: " + notification.getId());
            } else {
                notification.setStatus(NotificationStatus.FAILED);
                notification.setErrorMessage("Failed to send notification");
                logger.warning("Failed to send notification: " + notification.getId());
            }
            notificationDAO.update(notification);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error processing notification", e);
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
        logger.info("Sending email to: " + notification.getRecipient());
        logger.info("Subject: " + notification.getSubject());
        logger.info("Body: " + notification.getMessage());
        return true;
    }

    private boolean sendSMS(Notification notification) {
        logger.info("Sending SMS to: " + notification.getRecipient());
        logger.info("Message: " + notification.getMessage());
        return true;
    }

    private boolean sendPushNotification(Notification notification) {
        logger.info("Sending push notification to: " + notification.getRecipient());
        logger.info("Message: " + notification.getMessage());
        return true;
    }
}
