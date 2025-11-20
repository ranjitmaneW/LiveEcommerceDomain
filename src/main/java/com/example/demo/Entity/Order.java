package com.example.demo.Entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Data
@Table(name = "orders")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int quantity;

    private double totalAmount;

    private LocalDateTime orderTime;
    
    
 // In Order.java
 // true = success, false = failed
    private LocalDateTime paymentDate;
    
    private String paymentMethod; 

    
    private boolean paymentStatus; // true = success, false = failed

    

    


    private String status; // e.g., PLACED, SHIPPED, DELIVERED
    private LocalDateTime orderDate;
    
    
    // Relationships

    @ManyToOne
    @JoinColumn(name = "customer_id")
    private AppUser customer;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    @ManyToOne
    @JoinColumn(name = "delivery_address_id")
    private DeliveryAddress deliveryAddress;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<OrderItem> items;
}
    
    
    






/*







package com.example.demo.Entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int quantity;
    private double totalAmount;

    private LocalDateTime orderTime;
    private LocalDateTime orderDate;

    // Payment Details
    private boolean paymentStatus; // true = success, false = failed
    private LocalDateTime paymentDate;
    private String paymentMethod;

    // Order status like: PLACED, SHIPPED, DELIVERED, CANCELLED, etc.
    private String status;

    // Relationships

    @ManyToOne
    @JoinColumn(name = "customer_id")
    private AppUser customer;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    @ManyToOne
    @JoinColumn(name = "delivery_address_id")
    private DeliveryAddress deliveryAddress;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<OrderItem> items;
}






*/
