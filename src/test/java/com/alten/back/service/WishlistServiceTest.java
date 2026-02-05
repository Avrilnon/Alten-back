package com.alten.back.service;

import com.alten.back.model.Product;
import com.alten.back.model.User;
import com.alten.back.model.Wishlist;
import com.alten.back.repository.ProductRepository;
import com.alten.back.repository.UserRepository;
import com.alten.back.repository.WishlistRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WishlistServiceTest {

    @Mock
    private WishlistRepository wishlistRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private WishlistService wishlistService;

    private User user;
    private Product product;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(2L);
        user.setEmail("u@example.com");

        product = new Product();
        product.setId(20L);
    }

    @Test
    void addToWishlist_newItem_saves() {
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(productRepository.findById(product.getId())).thenReturn(Optional.of(product));
        when(wishlistRepository.findByUserId(user.getId())).thenReturn(Optional.empty());
        when(wishlistRepository.save(any(Wishlist.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Wishlist res = wishlistService.addToWishlist(user.getEmail(), product.getId());

        assertNotNull(res);
        assertEquals(1, res.getProducts().size());
        verify(wishlistRepository, atLeastOnce()).save(any(Wishlist.class));
    }

    @Test
    void addToWishlist_duplicate_doesNotAddAgain() {
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(productRepository.findById(product.getId())).thenReturn(Optional.of(product));

        Wishlist wl = new Wishlist();
        wl.setUser(user);
        wl.getProducts().add(product);

        when(wishlistRepository.findByUserId(user.getId())).thenReturn(Optional.of(wl));
        when(wishlistRepository.save(any(Wishlist.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Wishlist res = wishlistService.addToWishlist(user.getEmail(), product.getId());

        assertNotNull(res);
        assertEquals(1, res.getProducts().size());
        verify(wishlistRepository).save(any(Wishlist.class));
    }

    @Test
    void removeFromWishlist_removesItem() {
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));

        Wishlist wl = new Wishlist();
        wl.setUser(user);
        wl.getProducts().add(product);

        when(wishlistRepository.findByUserId(user.getId())).thenReturn(Optional.of(wl));
        when(wishlistRepository.save(any(Wishlist.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Wishlist res = wishlistService.removeFromWishlist(user.getEmail(), product.getId());

        assertNotNull(res);
        assertEquals(0, res.getProducts().size());
        verify(wishlistRepository).save(any(Wishlist.class));
    }
}
