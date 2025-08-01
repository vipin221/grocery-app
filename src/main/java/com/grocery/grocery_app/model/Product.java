package com.grocery.grocery_app.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // System Generated Product ID

    @Column(unique = true, nullable = false)
    private String productName;
    @Column(nullable = false)
    private BigDecimal price; // Use BigDecimal for currency
    @Column(nullable = false)
    private Integer quantity; // Stock quantity
}