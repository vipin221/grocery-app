package com.grocery.grocery_app.service;

import com.grocery.grocery_app.dto.ProductDto;
import com.grocery.grocery_app.exception.BadRequestException;
import com.grocery.grocery_app.exception.ResourceNotFoundException;
import com.grocery.grocery_app.model.Product;
import com.grocery.grocery_app.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    @Transactional
    public Product registerProduct(ProductDto productDto) {
        // Validate product name uniqueness
        if (productRepository.findByProductNameIgnoreCase(productDto.getProductName()).isPresent()) {
            throw new BadRequestException("Product with this name already exists.");
        }

        Product product = new Product();
        product.setProductName(productDto.getProductName());
        product.setPrice(productDto.getPrice());
        product.setQuantity(productDto.getQuantity());
        return productRepository.save(product);
    }

    @Transactional
    public Product updateProduct(Long productId, ProductDto productDto) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + productId));

        if (productDto.getProductName() != null && !productDto.getProductName().isBlank()) {
            Optional<Product> existingProduct = productRepository.findByProductNameIgnoreCase(productDto.getProductName());
            if (existingProduct.isPresent() && !existingProduct.get().getId().equals(productId)) {
                throw new BadRequestException("Product with this name already exists for another product.");
            }
            product.setProductName(productDto.getProductName());
        }

        if (productDto.getPrice() != null) {
            product.setPrice(productDto.getPrice());
        }

        if (productDto.getQuantity() != null) {
            product.setQuantity(productDto.getQuantity());
        }
        // For "Reserved" and "Customer ID" fields mentioned in requirements:
        // If these are part of the Product entity, they would be updated here.
        // However, typically "Reserved" and "Customer ID" would relate to an order item or a shopping cart,
        // not directly the base product definition.
        // For simplicity, I'm sticking to the core Product entity. If you need these,
        // define them in the Product model and add logic here.

        return productRepository.save(product);
    }

    @Transactional
    public void deleteProduct(Long productId) {
        if (!productRepository.existsById(productId)) {
            throw new ResourceNotFoundException("Product not found with ID: " + productId);
        }
        // Add logic to check if product is part of existing orders before deleting.
        // For simplicity, direct deletion is shown. In a real app, you might soft-delete or prevent deletion.
        productRepository.deleteById(productId);
    }

    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    public List<Product> searchProductsByName(String name) {
        // Spring Data JPA's findByProductNameContainingIgnoreCase handles SQL injection by using prepared statements.
        return productRepository.findByProductNameContainingIgnoreCase(name);
    }
}