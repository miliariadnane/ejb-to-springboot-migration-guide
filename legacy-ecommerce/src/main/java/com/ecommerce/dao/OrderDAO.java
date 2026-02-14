package com.ecommerce.dao;
import com.ecommerce.entity.Order;
import com.ecommerce.entity.OrderStatus;
import javax.ejb.Stateless;
import java.util.List;
@Stateless
public class OrderDAO extends GenericDAO<Order, Long> {

    public OrderDAO() {
        super(Order.class);
    }

    public List<Order> findByCustomerId(Long customerId) {
        return createNamedQuery("Order.findByCustomer")
                .setParameter("customerId", customerId)
                .getResultList();
    }

    public List<Order> findByStatus(OrderStatus status) {
        return createNamedQuery("Order.findByStatus")
                .setParameter("status", status)
                .getResultList();
    }

    public Order findByOrderNumber(String orderNumber) {
        return getEntityManager()
                .createQuery("SELECT o FROM Order o WHERE o.orderNumber = :orderNumber", Order.class)
                .setParameter("orderNumber", orderNumber)
                .getSingleResult();
    }
}
