package com.ecommerce.controller;

import com.ecommerce.entity.Payment;
import com.ecommerce.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<Payment> processPayment(@RequestBody Map<String, Object> paymentRequest) {
        Long orderId = Long.valueOf(paymentRequest.get("orderId").toString());
        String paymentMethod = paymentRequest.get("paymentMethod").toString();
        String cardLastFour = paymentRequest.get("cardLastFour").toString();

        Payment payment = paymentService.processPayment(orderId, paymentMethod, cardLastFour);
        return new ResponseEntity<>(payment, HttpStatus.CREATED);
    }

    @GetMapping("/{id}/validate")
    public ResponseEntity<Boolean> validatePayment(@PathVariable Long id) {
        boolean isValid = paymentService.validatePayment(id);
        return ResponseEntity.ok(isValid);
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<Payment>> getPaymentsByOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(paymentService.getPaymentsByOrder(orderId));
    }

    @PostMapping("/{id}/refund")
    public ResponseEntity<String> refundPayment(@PathVariable Long id) {
        paymentService.refundPayment(id);
        return ResponseEntity.ok("Payment refunded successfully");
    }
}
