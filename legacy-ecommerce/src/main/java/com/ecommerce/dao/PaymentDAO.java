package com.ecommerce.dao;
import com.ecommerce.entity.Payment;
import com.ecommerce.entity.PaymentStatus;
import javax.ejb.Stateless;
import java.util.List;

@Stateless
public class PaymentDAO extends GenericDAO<Payment, Long> {

    public PaymentDAO() {
        super(Payment.class);
    }

    public List<Payment> findByOrderId(Long orderId) {
        return createNamedQuery("Payment.findByOrder")
                .setParameter("orderId", orderId)
                .getResultList();
    }
    public List<Payment> findByStatus(PaymentStatus status) {
        return createNamedQuery("Payment.findByStatus")
                .setParameter("status", status)
                .getResultList();
    }
    public Payment findByTransactionId(String transactionId) {
        return getEntityManager()
                .createQuery("SELECT p FROM Payment p WHERE p.transactionId = :transactionId", Payment.class)
                .setParameter("transactionId", transactionId)
                .getSingleResult();
    }
}
