package com.ecommerce.ejb;
import com.ecommerce.dao.OrderDAO;
import com.ecommerce.dao.PaymentDAO;
import com.ecommerce.entity.Order;
import com.ecommerce.entity.Payment;
import com.ecommerce.entity.PaymentStatus;
import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Stateless
@TransactionAttribute(TransactionAttributeType.REQUIRED)
public class PaymentService {

    @EJB
    private PaymentDAO paymentDAO;

    @EJB
    private OrderDAO orderDAO;

    public Payment processPayment(Long orderId, String paymentMethod, String cardLastFour) {
        Order order = orderDAO.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setPaymentMethod(paymentMethod);
        payment.setAmount(order.getTotalAmount());
        payment.setCardLastFour(cardLastFour);
        payment.setStatus(PaymentStatus.PROCESSING);
        payment = paymentDAO.create(payment);
        boolean paymentSuccessful = processWithPaymentGateway(payment);
        if (paymentSuccessful) {
            payment.setStatus(PaymentStatus.COMPLETED);
            payment.setPaymentDate(LocalDateTime.now());
            payment.setTransactionId(generateTransactionId());
        } else {
            payment.setStatus(PaymentStatus.FAILED);
        }
        return paymentDAO.update(payment);
    }

    public boolean validatePayment(Long paymentId) {
        Payment payment = paymentDAO.findById(paymentId)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found: " + paymentId));
        return payment.getStatus() == PaymentStatus.COMPLETED &&
               payment.getTransactionId() != null;
    }

    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<Payment> getPaymentsByOrder(Long orderId) {
        return paymentDAO.findByOrderId(orderId);
    }

    public void refundPayment(Long paymentId) {
        Payment payment = paymentDAO.findById(paymentId)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found: " + paymentId));
        if (payment.getStatus() != PaymentStatus.COMPLETED) {
            throw new IllegalStateException("Can only refund completed payments");
        }
        boolean refundSuccessful = processRefundWithGateway(payment);
        if (refundSuccessful) {
            payment.setStatus(PaymentStatus.REFUNDED);
            paymentDAO.update(payment);
        } else {
            throw new RuntimeException("Refund processing failed");
        }
    }

    private boolean processWithPaymentGateway(Payment payment) {
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return true;
    }

    private boolean processRefundWithGateway(Payment payment) {
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return true;
    }

    private String generateTransactionId() {
        return "TXN-" + UUID.randomUUID().toString().toUpperCase();
    }
}
