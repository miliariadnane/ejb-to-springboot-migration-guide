package com.ecommerce.controller;

import com.ecommerce.entity.Order;
import com.ecommerce.entity.OrderItem;
import com.ecommerce.entity.OrderStatus;
import com.ecommerce.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/init")
    public ResponseEntity<String> initializeOrder(@RequestParam Long customerId) {
        orderService.initializeOrder(customerId);
        return ResponseEntity.ok("Order initialized for customer: " + customerId);
    }

    @PostMapping("/cart/items")
    public ResponseEntity<String> addToCart(@RequestParam Long productId,
                                           @RequestParam Integer quantity) {
        orderService.addItemToCart(productId, quantity);
        return ResponseEntity.ok("Item added to cart");
    }

    @DeleteMapping("/cart/items/{index}")
    public ResponseEntity<String> removeFromCart(@PathVariable int index) {
        orderService.removeItemFromCart(index);
        return ResponseEntity.ok("Item removed from cart");
    }

    @GetMapping("/cart/items")
    public ResponseEntity<List<OrderItem>> getCartItems() {
        return ResponseEntity.ok(orderService.getCartItems());
    }

    @GetMapping("/cart/total")
    public ResponseEntity<BigDecimal> getCartTotal() {
        return ResponseEntity.ok(orderService.calculateTotal());
    }

    @PostMapping("/shipping")
    public ResponseEntity<String> setShippingAddress(@RequestBody Map<String, String> address) {
        orderService.setShippingAddress(
            address.getOrDefault("address", ""),
            address.getOrDefault("city", ""),
            address.getOrDefault("country", ""),
            address.getOrDefault("postalCode", "")
        );
        return ResponseEntity.ok("Shipping address set");
    }

    @PostMapping("/submit")
    public ResponseEntity<Long> submitOrder() {
        Long orderId = orderService.submitOrder();
        return new ResponseEntity<>(orderId, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrder(@PathVariable Long id) {
        Order order = orderService.getOrderById(id);
        return ResponseEntity.ok(order);
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<Order>> getCustomerOrders(@PathVariable Long customerId) {
        return ResponseEntity.ok(orderService.getCustomerOrders(customerId));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<String> updateOrderStatus(@PathVariable Long id,
                                                    @RequestParam OrderStatus status) {
        orderService.updateOrderStatus(id, status);
        return ResponseEntity.ok("Order status updated");
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<String> cancelOrder(@PathVariable Long id) {
        orderService.cancelOrder(id);
        return ResponseEntity.ok("Order cancelled");
    }

    @DeleteMapping("/cart")
    public ResponseEntity<String> clearCart() {
        orderService.clearCart();
        return ResponseEntity.ok("Cart cleared");
    }
}
