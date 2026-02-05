package com.alten.back.service;

import com.alten.back.model.Product;
import com.alten.back.model.User;
import com.alten.back.model.Wishlist;
import com.alten.back.repository.ProductRepository;
import com.alten.back.repository.UserRepository;
import com.alten.back.repository.WishlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public Wishlist getWishlist(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return wishlistRepository.findByUserId(user.getId())
                .orElseGet(() -> createWishlist(user));
    }

    private Wishlist createWishlist(User user) {
        Wishlist wishlist = new Wishlist();
        wishlist.setUser(user);
        return wishlistRepository.save(wishlist);
    }

    public Wishlist addToWishlist(String userEmail, Long productId) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        Wishlist wishlist = wishlistRepository.findByUserId(user.getId())
                .orElseGet(() -> createWishlist(user));

        // Check if product already in wishlist
        boolean alreadyExists = wishlist.getProducts().stream()
                .anyMatch(p -> p.getId().equals(productId));

        if (!alreadyExists) {
            wishlist.getProducts().add(product);
        }

        return wishlistRepository.save(wishlist);
    }

    public Wishlist removeFromWishlist(String userEmail, Long productId) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Wishlist wishlist = wishlistRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Wishlist not found"));

        wishlist.getProducts().removeIf(product -> product.getId().equals(productId));

        return wishlistRepository.save(wishlist);
    }

    public void clearWishlist(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Wishlist wishlist = wishlistRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Wishlist not found"));

        wishlist.getProducts().clear();
        wishlistRepository.save(wishlist);
    }
}