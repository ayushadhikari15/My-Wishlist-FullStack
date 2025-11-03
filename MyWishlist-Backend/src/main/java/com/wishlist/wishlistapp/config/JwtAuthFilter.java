package com.wishlist.wishlistapp.config;

import com.wishlist.wishlistapp.service.JwtService;
import com.wishlist.wishlistapp.service.JpaUserDetailsService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    @Autowired
    private JwtService jwtService;

    @Autowired
    private JpaUserDetailsService jpaUserDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // Step 1: Request se 'Authorization' header nikaalein
        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String username;

        // Step 2: Check karein ki header hai ya 'Bearer ' token se shuru hota hai
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response); // Agar token nahi hai, toh request ko aage bhej dein
            return;
        }

        // Step 3: 'Bearer ' prefix ko hata kar asli token nikaalein
        jwt = authHeader.substring(7);

        try {
            // Step 4: Token se username nikaalein
            username = jwtService.extractUsername(jwt);

            // Step 5: Check karein ki username hai aur user abhi tak logged-in nahi hai
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                
                // Step 6: Database se user details load karein
                UserDetails userDetails = this.jpaUserDetailsService.loadUserByUsername(username);

                // Step 7: Token ko validate karein
                if (jwtService.isTokenValid(jwt, userDetails)) {
                    // Agar token valid hai, toh user ko logged-in set karein
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null, // Hum password nahi store kar rahe
                            userDetails.getAuthorities()
                    );
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    
                    // User ko Spring Security Context mein set karein
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        } catch (Exception e) {
            // Agar token parsing/validation mein koi error aata hai (jaise token expired)
            // Toh hum kuch nahi karte, user logged-in nahi hoga
            System.err.println("Cannot set user authentication: " + e.getMessage());
        }

        // Step 8: Request ko agle filter par bhej dein
        filterChain.doFilter(request, response);
    }
}