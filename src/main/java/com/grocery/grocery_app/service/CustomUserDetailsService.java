package com.grocery.grocery_app.service;

import com.grocery.grocery_app.model.User;
import com.grocery.grocery_app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import java.util.Collections;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));

        // Get the role string from the user object (e.g., "CUSTOMER" or "ROLE_CUSTOMER")
        String roleFromUser = user.getRole();

        // Ensure the role string starts with "ROLE_"
        if (!roleFromUser.startsWith("ROLE_")) {
            roleFromUser = "ROLE_" + roleFromUser;
        }

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .authorities(Collections.singletonList(new SimpleGrantedAuthority(roleFromUser)))
                .build();
    }
}