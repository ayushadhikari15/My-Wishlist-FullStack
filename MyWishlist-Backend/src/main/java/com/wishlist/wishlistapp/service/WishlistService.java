package com.wishlist.wishlistapp.service;

import com.wishlist.wishlistapp.model.User; 
import com.wishlist.wishlistapp.model.WishlistItem;
import com.wishlist.wishlistapp.repository.UserRepository; 
import com.wishlist.wishlistapp.repository.WishlistItemRepository;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.beans.factory.annotation.Autowired;
// Security imports
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException; 
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;

@Service
public class WishlistService {

    @Autowired
    private WishlistItemRepository wishlistItemRepository;
    
    @Autowired
    private UserRepository userRepository; // User ko fetch karne ke liye

    // Helper method: Logged-in user ko fetch karna
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || authentication.getName().equals("anonymousUser")) {
            throw new SecurityException("No authenticated user found");
        }
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

    // UPDATED: Current user ke items laayein
    public List<WishlistItem> getAllItemsForCurrentUser() {
        User currentUser = getCurrentUser();
        return wishlistItemRepository.findByUserId(currentUser.getId()); 
    }

    // UPDATED: Item ko current user se link karein
    public WishlistItem createItemFromUrl(String url) {
        User currentUser = getCurrentUser(); 
        try {
            Document doc = Jsoup.connect(url)
                                .userAgent("Mozilla/5.0")
                                .get();
            String title = doc.title();
            WishlistItem newItem = new WishlistItem();
            newItem.setItemUrl(url);
            newItem.setItemTitle(title);
            newItem.setPurchased(false);
            newItem.setUser(currentUser); // Item ko user se link karein
            return wishlistItemRepository.save(newItem);
        } catch (IOException e) {
            System.err.println("Error parsing URL: " + url);
            e.printStackTrace();
            return null; // Consider throwing a specific exception here
        } catch (IllegalArgumentException e) {
             System.err.println("Invalid URL provided: " + url);
             e.printStackTrace();
             return null; // Handle malformed URLs
        }
    }

    // UPDATED: Delete karne se pehle ownership check karein
    public void deleteItem(Long id) {
        User currentUser = getCurrentUser();
        WishlistItem item = wishlistItemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Item not found with id: " + id)); // Use a more specific exception like ItemNotFoundException
        if (!item.getUser().getId().equals(currentUser.getId())) {
            throw new SecurityException("User not authorized to delete this item");
        }
        wishlistItemRepository.deleteById(id);
    }

    // UPDATED: Update karne se pehle ownership check karein
    public WishlistItem markItemAsPurchased(Long id) {
        User currentUser = getCurrentUser();
        WishlistItem item = wishlistItemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Item not found with id: " + id)); // Use a more specific exception
         if (!item.getUser().getId().equals(currentUser.getId())) {
            throw new SecurityException("User not authorized to update this item");
        }
        item.setPurchased(true);
        return wishlistItemRepository.save(item);
    }
}