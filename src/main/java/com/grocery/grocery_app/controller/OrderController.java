package com.grocery.grocery_app.controller;

import com.grocery.grocery_app.dto.OrderDetailsDto;
import com.grocery.grocery_app.exception.ResourceNotFoundException;
// import com.grocery.grocery_app.model.Customer;
import com.grocery.grocery_app.repository.CustomerRepository;
import com.grocery.grocery_app.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final CustomerRepository customerRepository; // To map username to customerId

    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('CUSTOMER') and @customerRepository.findById(#customerId).get().getUser().username == authentication.name)")
    public ResponseEntity<List<OrderDetailsDto>> getCustomerOrderDetails(@PathVariable Long customerId) {
        List<OrderDetailsDto> orderDetails = orderService.getCustomerOrderDetails(customerId);
        if (orderDetails.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(orderDetails);
    }

    // Helper to get logged-in customer's actual ID from their username (email)
    private Long getLoggedInCustomerId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return customerRepository.findByEmail(username)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found for logged-in user: " + username))
                .getId();
    }

    // Simplified endpoint for logged-in customer to view their own orders
    @GetMapping("/my-orders")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<OrderDetailsDto>> getMyOrderDetails() {
        Long customerId = getLoggedInCustomerId();
        List<OrderDetailsDto> orderDetails = orderService.getCustomerOrderDetails(customerId);
        if (orderDetails.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(orderDetails);
    }
}