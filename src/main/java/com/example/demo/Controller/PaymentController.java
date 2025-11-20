package com.example.demo.Controller;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.Entity.Order;
import com.example.demo.Repostiory.OrderRepository;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/payment")

public class PaymentController {
@Autowired
    private  OrderRepository orderRepository;

    @PostMapping("/process")
    public ResponseEntity<?> processPayment(
            @RequestParam ("orderId")Long orderId,
            @RequestParam ("paymentMethod")String paymentMethod // UPI, CARD, COD, etc.
    ) {
        // 1. Find the order
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("❌ Order not found");
        }

        Order order = orderOpt.get();

        // 2. Simulate payment logic (always success for demo)
        boolean paymentSuccess = true; // You can randomize or simulate failure for testing

        // 3. Update order
        order.setPaymentMethod(paymentMethod.toUpperCase());
        order.setPaymentStatus(paymentSuccess);
        order.setPaymentDate(LocalDateTime.now());
        order.setStatus(paymentSuccess ? "PAID" : "PAYMENT_FAILED");

        orderRepository.save(order);

        if (paymentSuccess) {
            return ResponseEntity.ok("✅ Payment successful via " + paymentMethod.toUpperCase());
        } else {
            return ResponseEntity.status(402).body("❌ Payment failed. Please try again.");
        }
    }
}
