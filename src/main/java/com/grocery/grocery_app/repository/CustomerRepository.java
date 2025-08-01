package com.grocery.grocery_app.repository;

import com.grocery.grocery_app.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByEmail(String email);
    Optional<Customer> findByUserUsername(String username);
    Optional<Customer> findByContactNumber(String contactNumber);
    List<Customer> findByFullNameContainingIgnoreCase(String fullName);
}