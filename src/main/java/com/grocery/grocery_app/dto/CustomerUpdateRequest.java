package com.grocery.grocery_app.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CustomerUpdateRequest {
    @Size(min = 1, message = "Full Name cannot be empty")
    private String fullName;

    @Email(message = "Email should be a valid email format")
    private String email;

    @Size(min = 8, message = "Password must be at least 8 characters long")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]+$",
             message = "Password must contain at least one uppercase letter, one lowercase letter, one digit, and one special character")
    private String password; // Optional: Only set if updating password

    @Size(min = 1, message = "Address cannot be empty")
    private String address;

    @Pattern(regexp = "^\\d{10}$", message = "Contact Number must be 10 digits")
    private String contactNumber;
}