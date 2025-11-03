package com.wishlist.wishlistapp.repository;

import com.wishlist.wishlistapp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Spring Data JPA is username se user ko dhoondhne ka code
    // apne aap bana dega
    Optional<User> findByUsername(String username);
}