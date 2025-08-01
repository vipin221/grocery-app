package com.grocery.grocery_app;

import com.grocery.grocery_app.model.User;
import com.grocery.grocery_app.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class GroceryAppApplication {

    public static void main(String[] args) {
        SpringApplication.run(GroceryAppApplication.class, args);
    }

    // This CommandLineRunner will run once the application starts
    @Bean
    public CommandLineRunner createDefaultAdminUser(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            // Check if admin user already exists
            if (userRepository.findByUsername("admin").isEmpty()) {
                User adminUser = new User();
                adminUser.setUsername("admin");
                adminUser.setPassword(passwordEncoder.encode("admin123")); // Hashed password
                adminUser.setRole("ADMIN");
                userRepository.save(adminUser);
                System.out.println("Default admin user created: admin/admin123");
            }
        };
    }
}