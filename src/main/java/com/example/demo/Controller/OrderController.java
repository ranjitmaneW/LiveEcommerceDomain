package com.example.demo.Controller;
import com.example.demo.Entity.OrderItem;
import java.util.List;
import java.util.stream.Collectors;
import java.util.HashMap;
import java.util.Map;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.Entity.Order;
import com.example.demo.Repostiory.OrderRepository;

@RestController

@RequestMapping("/api/orders")

public class OrderController {
@Autowired
    private  OrderRepository orderRepository;

    @GetMapping("/track")
    public ResponseEntity<?> trackOrder(@RequestParam("orderId") Long orderId) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);

        if (orderOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Order not found"));
        }

        Order order = orderOpt.get();

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("orderId", order.getId());
        response.put("orderDate", order.getOrderDate());
        response.put("orderTime", order.getOrderTime());
        response.put("status", order.getStatus());

        // Payment Info
        Map<String, Object> paymentInfo = new HashMap<>();
        paymentInfo.put("status", order.isPaymentStatus() ? "SUCCESS" : "FAILED");
        paymentInfo.put("method", order.getPaymentMethod());
        paymentInfo.put("paymentDate", order.getPaymentDate());
        response.put("payment", paymentInfo);

        // Customer Info
        Map<String, Object> customerInfo = new HashMap<>();
        customerInfo.put("id", order.getCustomer().getId());
        customerInfo.put("name", order.getCustomer().getUsername());
        response.put("customer", customerInfo);

        // Delivery Address
        response.put("deliveryAddress", order.getDeliveryAddress().getFullAddress());

        // Product Info
        response.put("product", Map.of(
                "id", order.getProduct().getId(),
                "name", order.getProduct().getName()
        ));
        List<Map<String, Object>> itemList = order.getItems()
        	    .stream()
        	    .map((OrderItem item) -> {
        	        Map<String, Object> map = new HashMap<>();
        	        map.put("itemId", item.getId());
        	        map.put("productName", item.getProduct().getName());
        	        map.put("quantity", item.getQuantity());
        	        map.put("price", item.getPrice());
        	        return map;
        	    })
        	    .collect(Collectors.toList());


        response.put("items", itemList);

        return ResponseEntity.ok(response);
    }
}
