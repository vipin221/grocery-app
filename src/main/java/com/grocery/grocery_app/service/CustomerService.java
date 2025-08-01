package com.grocery.grocery_app.service;

import com.grocery.grocery_app.dto.CustomerRegistrationRequest;
import com.grocery.grocery_app.dto.CustomerUpdateRequest;
import com.grocery.grocery_app.exception.BadRequestException;
import com.grocery.grocery_app.exception.ResourceNotFoundException;
import com.grocery.grocery_app.model.Customer;
import com.grocery.grocery_app.model.User;
import com.grocery.grocery_app.repository.CustomerRepository;
import com.grocery.grocery_app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public Customer registerCustomer(CustomerRegistrationRequest request) {
        if (customerRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new BadRequestException("Email already registered.");
        }
        if (customerRepository.findByContactNumber(request.getContactNumber()).isPresent()) {
            throw new BadRequestException("Contact number already registered.");
        }

        User user = new User();
        user.setUsername(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole("CUSTOMER");
        user = userRepository.save(user);

        Customer customer = new Customer();
        customer.setFullName(request.getFullName());
        customer.setEmail(request.getEmail());
        customer.setAddress(request.getAddress());
        customer.setContactNumber(request.getContactNumber());
        customer.setUser(user);

        return customerRepository.save(customer);
    }

    @Transactional
    public Customer updateCustomer(Long customerId, CustomerUpdateRequest request) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + customerId));

        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            customer.setFullName(request.getFullName());
        }

        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            if (!customer.getEmail().equals(request.getEmail()) && customerRepository.findByEmail(request.getEmail()).isPresent()) {
                throw new BadRequestException("New email already registered by another customer.");
            }
            customer.setEmail(request.getEmail());
            customer.getUser().setUsername(request.getEmail());
        }

        if (request.getAddress() != null && !request.getAddress().isBlank()) {
            customer.setAddress(request.getAddress());
        }

        if (request.getContactNumber() != null && !request.getContactNumber().isBlank()) {
            if (!customer.getContactNumber().equals(request.getContactNumber()) && customerRepository.findByContactNumber(request.getContactNumber()).isPresent()) {
                throw new BadRequestException("New contact number already registered by another customer.");
            }
            customer.setContactNumber(request.getContactNumber());
        }

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            customer.getUser().setPassword(passwordEncoder.encode(request.getPassword()));
        }

        userRepository.save(customer.getUser());
        return customerRepository.save(customer);
    }

    public Optional<Customer> findByUsername(String username) {
        return customerRepository.findByUserUsername(username);
    }

    public Optional<Customer> getCustomerById(Long id) {
        return customerRepository.findById(id);
    }

    public List<Customer> searchCustomersByName(String name) {
        return customerRepository.findByFullNameContainingIgnoreCase(name);
    }
}