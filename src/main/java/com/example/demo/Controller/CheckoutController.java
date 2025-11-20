package com.example.demo.Controller;


import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.example.demo.Entity.AppUser;
import com.example.demo.Entity.Order;
import com.example.demo.Entity.Product;
import com.example.demo.Repostiory.AppUserRepository;
import com.example.demo.Repostiory.OrderRepository;
import com.example.demo.Repostiory.ProductRepository;

import java.time.LocalDateTime;
import java.util.Optional;

@RestController
@RequestMapping("/checkout")

public class CheckoutController {
@Autowired
    private  ProductRepository productRepository;
    @Autowired
    private  AppUserRepository appUserRepository;
    @Autowired
    private  OrderRepository orderRepository;

    // Endpoint: /checkout/init
    @PostMapping("/init")
    public ResponseEntity<?> checkoutProduct(
            @RequestParam ("productId")Long productId,
            @RequestParam("quantity") int quantity,
            Authentication authentication) {

        Optional<Product> productOpt = productRepository.findById(productId);
        if (productOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Product not found");
        }

        Product product = productOpt.get();

        if (product.getStockQuantity() < quantity) {
            return ResponseEntity.badRequest().body("Not enough stock available");
        }

        // Get customer from current logged-in user
        String email = authentication.getName(); // get email from JWT
        AppUser customer = appUserRepository.findByEmail(email);

        // Create Order
        Order order = Order.builder()
                .customer(customer)
                .product(product)
                .quantity(quantity)
                .totalAmount(quantity * product.getPrice())
                .orderTime(LocalDateTime.now())
                .build();

        orderRepository.save(order);

        // Update stock
        product.setStockQuantity(product.getStockQuantity() - quantity);
        productRepository.save(product);

        return ResponseEntity.ok("Order placed successfully. Total: ₹" + order.getTotalAmount());
    }
}
