package com.example.demo.Entity;

import ch.qos.logback.core.joran.spi.NoAutoStart;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Data;

@Entity
@Data
@AllArgsConstructor
@NoAutoStart
	public class OrderItem {
	    @Id
	    @GeneratedValue(strategy = GenerationType.AUTO)
	    private Long id;

	    @ManyToOne
	    private Product product;

	    private int quantity;
	    private double discountedPrice;
	    private double price; // 👈 Add this field if it makes sense in your model

	    
	    
	    @ManyToOne
	    private Order order;
	}


