package com.grocery.grocery_app.service;

import com.grocery.grocery_app.dto.LoginResponse;
import com.grocery.grocery_app.exception.AuthException;
import com.grocery.grocery_app.model.User;
import com.grocery.grocery_app.repository.UserRepository;
import com.grocery.grocery_app.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    public LoginResponse authenticateAndGetToken(String username, String password) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password)
            );

            var userDetails = (org.springframework.security.core.userdetails.User) authentication.getPrincipal();
            String token = jwtUtil.generateToken(userDetails);
            String role = userDetails.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .findFirst()
                    .orElse("UNKNOWN").replace("ROLE_", "");

            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found after authentication"));

            return new LoginResponse(token, role, user.getId());

        } catch (AuthenticationException e) {
            throw new AuthException("Invalid username or password.");
        }
    }
}
