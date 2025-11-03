package com.wishlist.wishlistapp.controller;

import com.wishlist.wishlistapp.dto.AuthRequest;
import com.wishlist.wishlistapp.model.User;
import com.wishlist.wishlistapp.service.AuthService;
import com.wishlist.wishlistapp.service.JwtService; // Naya import
import com.wishlist.wishlistapp.service.JpaUserDetailsService; // Naya import

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
// SecurityContextHolder ko abhi ke liye hata dete hain, stateful session nahi chahiye
import org.springframework.security.core.userdetails.UserDetails; // Naya import
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;

import java.util.Map; // Naya import

@RestController
@RequestMapping("/api/auth")
@CrossOrigin("http://localhost:3000")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtService jwtService; // Naya import

    @Autowired
    private JpaUserDetailsService jpaUserDetailsService; // Naya import

    // API 1: Naya User Register karna
    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@RequestBody AuthRequest authRequest) {
        User registeredUser = authService.registerUser(authRequest);

        if (registeredUser == null) {
            return ResponseEntity.status(400).body("Username is already taken!");
        }
        return ResponseEntity.ok("User registered successfully!");
    }

    // API 2: User ko Login karna (Updated)
    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody AuthRequest authRequest) { // Response type badal gaya
        try {
            // Step 1: User ko authenticate karein
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    authRequest.getUsername(),
                    authRequest.getPassword()
                )
            );

            // Step 2: Agar authentication successful hai, toh UserDetails fetch karein
            final UserDetails userDetails = jpaUserDetailsService.loadUserByUsername(authRequest.getUsername());

            // Step 3: Naya JWT (Token) generate karein
            final String token = jwtService.generateToken(userDetails);

            // Step 4: Token ko JSON response mein return karein
            return ResponseEntity.ok(Map.of("token", token));

        } catch (Exception e) {
            // Agar authentication fail hua
            return ResponseEntity.status(401).body("Invalid username or password");
        }
    }
}