package com.wishlist.wishlistapp.controller;

import com.wishlist.wishlistapp.model.WishlistItem;
import com.wishlist.wishlistapp.service.WishlistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*; // Wildcard import for simplicity

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/wishlist")
@CrossOrigin("http://localhost:3000") // CORS yahaan bhi zaroori hai
public class WishlistController {

    @Autowired
    private WishlistService wishlistService;

    // UPDATED: Naya service method call karein
    @GetMapping
    public ResponseEntity<List<WishlistItem>> getAllItemsForCurrentUser() {
       try {
            List<WishlistItem> items = wishlistService.getAllItemsForCurrentUser();
            return ResponseEntity.ok(items);
        } catch (SecurityException e) {
             // Agar getCurrentUser() fail hota hai (token nahi hai/invalid hai)
            return ResponseEntity.status(401).build(); // Unauthorized
        }
    }

    // Baaki methods pehle jaise hi hain service calls ke liye
    @PostMapping
    public ResponseEntity<?> createItem(@RequestBody Map<String, String> payload) {
        String url = payload.get("url");
        if (url == null || url.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "URL cannot be empty"));
        }
        try {
            WishlistItem newItem = wishlistService.createItemFromUrl(url);
            if (newItem == null) {
                // Service mein error hua (e.g., parsing failed)
                return ResponseEntity.status(500).body(Map.of("error", "Could not process URL"));
            }
            return ResponseEntity.ok(newItem);
        } catch (SecurityException e) {
             return ResponseEntity.status(401).build(); // Unauthorized
        } catch (Exception e) {
            // Any other unexpected error
            return ResponseEntity.status(500).body(Map.of("error", "An unexpected error occurred"));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteItem(@PathVariable Long id) {
        try {
            wishlistService.deleteItem(id);
            return ResponseEntity.noContent().build(); 
        } catch (SecurityException e) { // User is not the owner or not logged in
            return ResponseEntity.status(403).build(); // Forbidden (preferred over 401 if logged in but wrong user)
        } catch (RuntimeException e) { // Includes ItemNotFoundException if you implement it
             if (e.getMessage() != null && e.getMessage().contains("Item not found")) {
                return ResponseEntity.notFound().build();
             }
             // Handle other RuntimeExceptions if needed, or rethrow/log
             return ResponseEntity.status(500).build(); // Generic server error for unexpected issues
        }
    }

    @PutMapping("/{id}/purchase")
    public ResponseEntity<?> markAsPurchased(@PathVariable Long id) {
         try {
            WishlistItem updatedItem = wishlistService.markItemAsPurchased(id);
             return ResponseEntity.ok(updatedItem); 
        } catch (SecurityException e) { // User is not the owner or not logged in
            return ResponseEntity.status(403).build(); // Forbidden
         } catch (RuntimeException e) { // Includes ItemNotFoundException
             if (e.getMessage() != null && e.getMessage().contains("Item not found")) {
                return ResponseEntity.notFound().build();
             }
             return ResponseEntity.status(500).body(Map.of("error", "An unexpected error occurred"));
         }
    }
}