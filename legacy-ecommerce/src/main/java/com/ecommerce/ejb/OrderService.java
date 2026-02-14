package com.ecommerce.ejb;
import com.ecommerce.dao.CustomerDAO;
import com.ecommerce.dao.OrderDAO;
import com.ecommerce.dao.ProductDAO;
import com.ecommerce.entity.*;
import javax.ejb.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Stateful
@TransactionAttribute(TransactionAttributeType.REQUIRED)
public class OrderService {

    @EJB
    private OrderDAO orderDAO;

    @EJB
    private CustomerDAO customerDAO;

    @EJB
    private ProductDAO productDAO;

    @EJB
    private ProductService productService;

    @EJB
    private PaymentService paymentService;

    private Order currentOrder;

    private List<OrderItem> cartItems = new ArrayList<>();

    public void initializeOrder(Long customerId) {
        Customer customer = customerDAO.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found: " + customerId));
        currentOrder = new Order();
        currentOrder.setCustomer(customer);
        currentOrder.setOrderNumber(generateOrderNumber());
        currentOrder.setStatus(OrderStatus.PENDING);
        cartItems.clear();
    }

    public void addItemToCart(Long productId, Integer quantity) {
        if (currentOrder == null) {
            throw new IllegalStateException("Order not initialized. Call initializeOrder first.");
        }
        Product product = productDAO.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));
        if (!product.isAvailable()) {
            throw new IllegalStateException("Product not available: " + product.getName());
        }
        if (product.getStockQuantity() < quantity) {
            throw new IllegalStateException("Insufficient stock for product: " + product.getName());
        }
        OrderItem item = new OrderItem(product, quantity);
        cartItems.add(item);
    }

    public void removeItemFromCart(int index) {
        if (index >= 0 && index < cartItems.size()) {
            cartItems.remove(index);
        }
    }

    public BigDecimal calculateTotal() {
        return cartItems.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void setShippingAddress(String address, String city, String country, String postalCode) {
        if (currentOrder == null) {
            throw new IllegalStateException("Order not initialized.");
        }
        currentOrder.setShippingAddress(address);
        currentOrder.setShippingCity(city);
        currentOrder.setShippingCountry(country);
        currentOrder.setShippingPostalCode(postalCode);
    }

    public Long submitOrder() {
        if (currentOrder == null || cartItems.isEmpty()) {
            throw new IllegalStateException("Cannot submit empty order.");
        }
        currentOrder.setTotalAmount(calculateTotal());
        for (OrderItem item : cartItems) {
            currentOrder.addOrderItem(item);
        }
        orderDAO.create(currentOrder);
        for (OrderItem item : cartItems) {
            productService.decreaseStock(item.getProduct().getId(), item.getQuantity());
        }
        currentOrder.setStatus(OrderStatus.CONFIRMED);
        orderDAO.update(currentOrder);
        Long orderId = currentOrder.getId();
        currentOrder = null;
        cartItems.clear();
        return orderId;
    }

    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public Order getOrderById(Long orderId) {
        return orderDAO.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
    }

    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<Order> getCustomerOrders(Long customerId) {
        return orderDAO.findByCustomerId(customerId);
    }
    public void updateOrderStatus(Long orderId, OrderStatus status) {
        Order order = getOrderById(orderId);
        order.setStatus(status);
        if (status == OrderStatus.SHIPPED) {
            order.setShippedDate(LocalDateTime.now());
        } else if (status == OrderStatus.DELIVERED) {
            order.setDeliveredDate(LocalDateTime.now());
        }
        orderDAO.update(order);
    }

    public void cancelOrder(Long orderId) {
        Order order = getOrderById(orderId);
        if (order.getStatus() == OrderStatus.SHIPPED ||
            order.getStatus() == OrderStatus.DELIVERED) {
            throw new IllegalStateException("Cannot cancel shipped or delivered order");
        }
        for (OrderItem item : order.getOrderItems()) {
            Product product = item.getProduct();
            product.increaseStock(item.getQuantity());
            productDAO.update(product);
        }
        order.setStatus(OrderStatus.CANCELLED);
        orderDAO.update(order);
    }

    public List<OrderItem> getCartItems() {
        return new ArrayList<>(cartItems);
    }
    @Remove
    public void checkout() {
        currentOrder = null;
        cartItems.clear();
    }

    private String generateOrderNumber() {
        return "ORD-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
