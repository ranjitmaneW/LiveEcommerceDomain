package com.example.demo.Entity;

import java.util.Map;
import java.util.Optional;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class DeliveryAddress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fullName;
    private String phoneNumber;
    private String addressLine;
    private String city;
    private String state;
    private String pincode;
    private String addressType; // HOME, WORK, etc.
    private boolean selected = false;


    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    @JsonIgnore  // 👈 Add this to prevent recursion
    private AppUser customer;


    // This method generates a simplified JSON representation of the customer (only ID)
    @Transient
    @JsonProperty("customer")
    public Map<String, Object> getCustomerIdOnly() {
        return Map.of("id", customer != null ? customer.getId() : null);
    }

    // ✅ Add this method to generate full address as a single string
    public String getFullAddress() {
        return fullName + ", " + phoneNumber + ", " + addressLine + ", " + city + ", " + state + " - " + pincode + " (" + addressType + ")";
    }
    
    
    
    
    
    
    
    
    
    }
