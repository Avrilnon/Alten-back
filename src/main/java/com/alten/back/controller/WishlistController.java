package com.alten.back.controller;

import com.alten.back.model.Wishlist;
import com.alten.back.service.WishlistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/wishlist")
@RequiredArgsConstructor
@Tag(name = "Wishlist")
public class WishlistController {

    private final WishlistService wishlistService;

    @GetMapping
    @Operation(summary = "Get user's wishlist")
    public ResponseEntity<Wishlist> getWishlist(HttpServletRequest request) {
        String userEmail = (String) request.getAttribute("userEmail");
        return ResponseEntity.ok(wishlistService.getWishlist(userEmail));
    }

    @PostMapping("/items/{productId}")
    @Operation(summary = "Add product to wishlist")
    public ResponseEntity<Wishlist> addToWishlist(
            @PathVariable Long productId,
            HttpServletRequest request) {
        String userEmail = (String) request.getAttribute("userEmail");
        return ResponseEntity.ok(wishlistService.addToWishlist(userEmail, productId));
    }

    @DeleteMapping("/items/{productId}")
    public ResponseEntity<Wishlist> removeFromWishlist(
            @PathVariable Long productId,
            HttpServletRequest request) {
        String userEmail = (String) request.getAttribute("userEmail");
        return ResponseEntity.ok(wishlistService.removeFromWishlist(userEmail, productId));
    }

    @DeleteMapping
    public ResponseEntity<Void> clearWishlist(HttpServletRequest request) {
        String userEmail = (String) request.getAttribute("userEmail");
        wishlistService.clearWishlist(userEmail);
        return ResponseEntity.noContent().build();
    }
}