package com.ecommerce.dao;
import com.ecommerce.entity.Notification;
import com.ecommerce.entity.NotificationType;
import javax.ejb.Stateless;
import java.util.List;
@Stateless
public class NotificationDAO extends GenericDAO<Notification, Long> {

    public NotificationDAO() {
        super(Notification.class);
    }

    public List<Notification> findByCustomerId(Long customerId) {
        return createNamedQuery("Notification.findByCustomer")
                .setParameter("customerId", customerId)
                .getResultList();
    }

    public List<Notification> findByType(NotificationType type) {
        return createNamedQuery("Notification.findByType")
                .setParameter("type", type)
                .getResultList();
    }
}
