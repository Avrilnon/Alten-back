package com.alten.back.controller;

import com.alten.back.model.Cart;
import com.alten.back.service.CartService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartControllerTest {

    @Mock
    private CartService cartService;

    @InjectMocks
    private CartController cartController;

    @Mock
    private HttpServletRequest request;

    @Test
    void getCart_callsService_andReturnsCart() {
        when(request.getAttribute("userEmail")).thenReturn("u@u.com");
        Cart c = new Cart();
        when(cartService.getCart("u@u.com")).thenReturn(c);

        ResponseEntity<Cart> resp = cartController.getCart(request);

        assertEquals(200, resp.getStatusCode().value());
        assertEquals(c, resp.getBody());
    }
}
