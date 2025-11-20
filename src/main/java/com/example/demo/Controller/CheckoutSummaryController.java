package com.example.demo.Controller;

import java.time.LocalDate;
import java.util.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.demo.Entity.AppUser;
import com.example.demo.Entity.DeliveryAddress;
import com.example.demo.Entity.Order;
import com.example.demo.Entity.OrderItem;
import com.example.demo.Repostiory.AppUserRepository;
import com.example.demo.Repostiory.DeliveryAddressRepository;
import com.example.demo.Repostiory.OrderRepository;
import com.example.demo.Repostiory.SuperCoinRepository;

@RestController
@RequestMapping("/checkout")
public class CheckoutSummaryController {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private DeliveryAddressRepository addressRepository;

    @Autowired
    private SuperCoinRepository superCoinRepository;

    @GetMapping("/summary/{orderId}")
    public ResponseEntity<?> getOrderSummary(@PathVariable Long orderId) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Order not found");
        }

        Order order = orderOpt.get();
        AppUser customer = order.getCustomer(); // Assuming Order has a relation with AppUser

        DeliveryAddress selectedAddress = addressRepository.findByCustomer(customer)
            .stream()
            .filter(DeliveryAddress::isSelected)
            .findFirst()
            .orElse(null);

        if (selectedAddress == null) {
            return ResponseEntity.badRequest().body("No delivery address selected");
        }

        List<Map<String, Object>> items = new ArrayList<>();
        double total = 0;

        for (OrderItem item : order.getItems()) {
            double itemTotal = item.getDiscountedPrice() * item.getQuantity();
            total += itemTotal;

            Map<String, Object> itemMap = new HashMap<>();
            itemMap.put("productName", item.getProduct().getName());
            itemMap.put("price", item.getProduct().getPrice());
            itemMap.put("discountedPrice", item.getDiscountedPrice());
            itemMap.put("quantity", item.getQuantity());
            itemMap.put("finalPrice", itemTotal);
            itemMap.put("imageUrl", item.getProduct().getImageUrl());
            itemMap.put("seller", item.getProduct().getVendor());
            itemMap.put("deliveryBy", LocalDate.now().plusDays(1));
            itemMap.put("isOpenBoxDelivery", true);

            items.add(itemMap);
        }

        int superCoins = superCoinRepository.findBalanceByCustomerEmail(customer.getEmail());
        int coinsUsed = Math.min(superCoins, 50);
        double coinDiscount = coinsUsed;

        Map<String, Object> response = new HashMap<>();
        response.put("orderId", order.getId());
        response.put("customerEmail", customer.getEmail());
        response.put("deliveryAddress", selectedAddress.getFullAddress());
        response.put("items", items);
        response.put("superCoins", Map.of(
                "balance", superCoins,
                "discountValue", coinDiscount,
                "coinsUsed", coinsUsed
        ));
        response.put("totalAmount", total);
        response.put("discountedAmount", total);
        response.put("finalAmountAfterCoins", total - coinDiscount);
        response.put("paymentStatus", order.isPaymentStatus() ? "PAID" : "PENDING");
        response.put("deliveryCharge", 0);
        response.put("expectedDelivery", LocalDate.now().plusDays(1));

        return ResponseEntity.ok(response);
    }
}
