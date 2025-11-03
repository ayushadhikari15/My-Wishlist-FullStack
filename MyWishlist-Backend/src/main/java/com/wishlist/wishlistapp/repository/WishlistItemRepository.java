package com.wishlist.wishlistapp.repository;

import com.wishlist.wishlistapp.model.WishlistItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List; // Import List

@Repository
public interface WishlistItemRepository extends JpaRepository<WishlistItem, Long> {

    // NAYA METHOD: User ID ke basis par items fetch karna
    List<WishlistItem> findByUserId(Long userId); 
}