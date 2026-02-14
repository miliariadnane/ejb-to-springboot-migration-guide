package com.ecommerce.service;

import com.ecommerce.entity.*;
import com.ecommerce.repository.CustomerRepository;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.SessionScope;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@SessionScope
@Transactional
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final ProductService productService;

    private Order currentOrder;
    private List<OrderItem> cartItems = new ArrayList<>();

    public void initializeOrder(Long customerId) {
        Customer customer = customerRepository.findById(customerId)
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
        
        Product product = productRepository.findById(productId)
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

        orderRepository.save(currentOrder);

        for (OrderItem item : cartItems) {
            productService.decreaseStock(item.getProduct().getId(), item.getQuantity());
        }

        currentOrder.setStatus(OrderStatus.CONFIRMED);
        orderRepository.save(currentOrder);

        Long orderId = currentOrder.getId();

        currentOrder = null;
        cartItems.clear();
        
        return orderId;
    }

    @Transactional(readOnly = true)
    public Order getOrderById(Long orderId) {
        return orderRepository.findByIdWithDetails(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
    }

    @Transactional(readOnly = true)
    public List<Order> getCustomerOrders(Long customerId) {
        return orderRepository.findByCustomerIdWithDetails(customerId);
    }

    public void updateOrderStatus(Long orderId, OrderStatus status) {
        Order order = getOrderById(orderId);
        order.setStatus(status);

        var now = LocalDateTime.now();
        switch (status) {
            case SHIPPED -> order.setShippedDate(now);
            case DELIVERED -> order.setDeliveredDate(now);
            default -> { }
        }

        orderRepository.save(order);
    }

    public void cancelOrder(Long orderId) {
        Order order = getOrderById(orderId);

        if (switch (order.getStatus()) {
            case SHIPPED, DELIVERED -> true;
            default -> false;
        }) {
            throw new IllegalStateException("Cannot cancel shipped or delivered order");
        }

        for (OrderItem item : order.getOrderItems()) {
            Product product = item.getProduct();
            product.increaseStock(item.getQuantity());
            productRepository.save(product);
        }
        
        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);
    }

    public List<OrderItem> getCartItems() {
        return new ArrayList<>(cartItems);
    }

    public void clearCart() {
        currentOrder = null;
        cartItems.clear();
    }

    private String generateOrderNumber() {
        return "ORD-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
