package com.wishlist.wishlistapp.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
// Sahi import
import javax.crypto.SecretKey; 
import java.util.Date;
import java.util.function.Function;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    // Yeh ek secret key hai. Asli project mein yeh properties file mein honi chahiye.
    // Yeh bahut zaroori hai ki yeh lambi aur complex ho.
    private static final String SECRET_KEY = "413F4428472B4B6250655368566D5970337336763979244226452948404D6351";

    // 1. Token Generate karna
    public String generateToken(UserDetails userDetails) {
        return Jwts.builder()
                .subject(userDetails.getUsername()) // Token mein user ka naam store karein
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24)) // Token ko 24 ghante ke liye valid rakhein
                .signWith(getSigningKey()) // Secret key se sign karein
                .compact();
    }

    // 2. Token se Username nikaalna
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    // 3. Token ko Validate karna
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    // --- Private Helper Methods ---

    private boolean isTokenExpired(String token) {
        return extractClaim(token, Claims::getExpiration).before(new Date());
    }

    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        // Token ko parse karke uske andar ka data (payload) nikaalein
        return Jwts.parser()
                // --- YAHAN BADLAAV HAI ---
                // .key() ko waapas .verifyWith() kar diya hai
                .verifyWith(getSigningKey()) 
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // Return type 'SecretKey' bilkul sahi hai
    private SecretKey getSigningKey() {
        byte[] keyBytes = SECRET_KEY.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}