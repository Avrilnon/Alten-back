package com.alten.back.service;

import com.alten.back.model.Cart;
import com.alten.back.model.CartItem;
import com.alten.back.model.Product;
import com.alten.back.model.User;
import com.alten.back.repository.CartRepository;
import com.alten.back.repository.ProductRepository;
import com.alten.back.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private CartService cartService;

    private User user;
    private Product product;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(10L);
        user.setEmail("u@example.com");

        product = new Product();
        product.setId(100L);
        product.setName("P");
    }

    @Test
    void addToCart_noCart_createsCartAndAddsItem() {
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(productRepository.findById(product.getId())).thenReturn(Optional.of(product));
        when(cartRepository.findByUserId(user.getId())).thenReturn(Optional.empty());
        when(cartRepository.save(any(Cart.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Cart result = cartService.addToCart(user.getEmail(), product.getId(), 2);

        assertNotNull(result);
        assertEquals(user, result.getUser());
        assertEquals(1, result.getItems().size());
        CartItem item = result.getItems().get(0);
        assertEquals(product, item.getProduct());
        assertEquals(2, item.getQuantity());

        // service may call save during createCart and again when saving the updated cart
        verify(cartRepository, atLeastOnce()).save(any(Cart.class));
    }

    @Test
    void addToCart_existingItem_incrementsQuantity() {
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(productRepository.findById(product.getId())).thenReturn(Optional.of(product));

        Cart cart = new Cart();
        cart.setId(5L);
        cart.setUser(user);
        CartItem existing = new CartItem();
        existing.setId(1L);
        existing.setCart(cart);
        existing.setProduct(product);
        existing.setQuantity(1);
        List<CartItem> items = new ArrayList<>();
        items.add(existing);
        cart.setItems(items);

        when(cartRepository.findByUserId(user.getId())).thenReturn(Optional.of(cart));
        when(cartRepository.save(any(Cart.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Cart res = cartService.addToCart(user.getEmail(), product.getId(), 3);

        assertNotNull(res);
        assertEquals(1, res.getItems().size());
        assertEquals(4, res.getItems().get(0).getQuantity());

        verify(cartRepository).save(any(Cart.class));
    }

    @Test
    void updateCartItem_quantityZero_removesItem() {
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));

        Cart cart = new Cart();
        cart.setUser(user);
        CartItem item = new CartItem();
        Product p2 = new Product();
        p2.setId(product.getId());
        item.setProduct(p2);
        item.setQuantity(2);
        cart.getItems().add(item);

        when(cartRepository.findByUserId(user.getId())).thenReturn(Optional.of(cart));
        when(cartRepository.save(any(Cart.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Cart res = cartService.updateCartItem(user.getEmail(), product.getId(), 0);

        assertNotNull(res);
        assertEquals(0, res.getItems().size());

        verify(cartRepository).save(any(Cart.class));
    }

    @Test
    void removeFromCart_removesItem() {
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));

        Cart cart = new Cart();
        cart.setUser(user);
        CartItem item = new CartItem();
        Product p2 = new Product();
        p2.setId(product.getId());
        item.setProduct(p2);
        item.setQuantity(2);
        cart.getItems().add(item);

        when(cartRepository.findByUserId(user.getId())).thenReturn(Optional.of(cart));
        when(cartRepository.save(any(Cart.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Cart res = cartService.removeFromCart(user.getEmail(), product.getId());

        assertNotNull(res);
        assertEquals(0, res.getItems().size());

        verify(cartRepository).save(any(Cart.class));
    }
}
