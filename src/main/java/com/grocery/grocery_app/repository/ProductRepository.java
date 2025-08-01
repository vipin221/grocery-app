package com.grocery.grocery_app.repository;

import com.grocery.grocery_app.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findByProductNameIgnoreCase(String productName); // For exact product name search
    List<Product> findByProductNameContainingIgnoreCase(String productName); // For partial product name search
}