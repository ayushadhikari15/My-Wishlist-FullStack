package com.wishlist.wishlistapp.service;

import com.wishlist.wishlistapp.model.User;
import com.wishlist.wishlistapp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections; // Ise import karein

@Service
public class JpaUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Step 1: Hamaare UserRepository ka istemaal karke user ko dhoondhein
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));

        // Step 2: Hamaare custom 'User' object ko Spring Security ke 'UserDetails' object mein badlein
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                Collections.emptyList() // Hum roles (jaise ADMIN) ka istemaal nahi kar rahe hain, isliye khaali list
        );
    }
}