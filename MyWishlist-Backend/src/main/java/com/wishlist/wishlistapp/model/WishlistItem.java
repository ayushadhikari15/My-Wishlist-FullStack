package com.wishlist.wishlistapp.model;

import com.fasterxml.jackson.annotation.JsonIgnore; // Naya import

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType; // Naya import
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn; // Naya import
import jakarta.persistence.ManyToOne; // Naya import
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "wishlist_items")
public class WishlistItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 2048)
    private String itemUrl;

    @Column(nullable = false)
    private String itemTitle;

    @Column(name = "is_purchased")
    private boolean isPurchased = false;

    @Column(name = "added_date", updatable = false)
    private LocalDateTime addedDate = LocalDateTime.now();

    // === NAYA CODE SHURU ===

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false) // Foreign key column ka naam
    @JsonIgnore // User object ko response mein mat bhejo (loop ban jaayega)
    private User user;

    // === NAYA CODE KHATAM ===


    // --- Getters and Setters ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getItemUrl() {
        return itemUrl;
    }

    public void setItemUrl(String itemUrl) {
        this.itemUrl = itemUrl;
    }

    public String getItemTitle() {
        return itemTitle;
    }

    public void setItemTitle(String itemTitle) {
        this.itemTitle = itemTitle;
    }

    public boolean isPurchased() {
        return isPurchased;
    }

    public void setPurchased(boolean isPurchased) {
        this.isPurchased = isPurchased;
    }

    public LocalDateTime getAddedDate() {
        return addedDate;
    }

    public void setAddedDate(LocalDateTime addedDate) {
        this.addedDate = addedDate;
    }

    // Naye user field ke liye getters/setters
    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}