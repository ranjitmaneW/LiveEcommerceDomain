package com.example.demo.Entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    private String vendor;           // e.g., VeBNoR
    private String name;             // e.g., Men Regular Fit Printed Spread Collar Casual Shirt
    private String description;
    private String category;         // e.g., Men's Clothing
    private double price;            // e.g., 182
    private double originalPrice;    // e.g., 999
    private int stockQuantity;
    private String imageUrl;

    private LocalDateTime createdAt = LocalDateTime.now();

}
