package com.wishlist.wishlistapp.model;

import com.fasterxml.jackson.annotation.JsonIgnore; // Naya import

import jakarta.persistence.CascadeType; // Naya import
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType; // Naya import
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany; // Naya import
import jakarta.persistence.Table;

import java.util.List; // Naya import

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    @JsonIgnore // Password ko API response mein kabhi mat bhejna
    private String password;

    // === NAYA CODE SHURU ===

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore // List ko bhi response mein mat bhejo (loop ban jaayega)
    private List<WishlistItem> items;

    // === NAYA CODE KHATAM ===


    // --- Getters and Setters ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    // Naye list ke liye getters/setters
    public List<WishlistItem> getItems() {
        return items;
    }

    public void setItems(List<WishlistItem> items) {
        this.items = items;
    }
}