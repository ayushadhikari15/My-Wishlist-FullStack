package com.wishlist.wishlistapp.service;

import com.wishlist.wishlistapp.dto.AuthRequest;
import com.wishlist.wishlistapp.model.User;
import com.wishlist.wishlistapp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder; // SecurityConfig se inject hoga

    // Naya User Register karne ka logic
    public User registerUser(AuthRequest authRequest) {
        // Check karein ki user pehle se exist toh nahi karta
        if (userRepository.findByUsername(authRequest.getUsername()).isPresent()) {
            // Abhi ke liye hum null return kar rahe hain, 
            // baad mein isse accha error handling kar sakte hain
            return null; 
        }

        // Naya user object banayein
        User newUser = new User();
        newUser.setUsername(authRequest.getUsername());
        
        // --- Sabse Zaroori ---
        // Password ko encrypt (hash) karke set karein
        newUser.setPassword(passwordEncoder.encode(authRequest.getPassword()));

        // Naye user ko database mein save karein
        return userRepository.save(newUser);
    }
}