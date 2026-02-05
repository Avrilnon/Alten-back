package com.alten.back.controller;

import com.alten.back.dto.LoginRequest;
import com.alten.back.dto.RegisterRequest;
import com.alten.back.service.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    @Test
    void register_callsService_andReturnsResponse() {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("a@b.com");
        when(authService.register(req)).thenReturn(Map.of("token", "t"));

        ResponseEntity<?> resp = authController.register(req);

        assertEquals(200, resp.getStatusCode().value());
        Map body = (Map) resp.getBody();
        assertNotNull(body);
        assertTrue(body.containsKey("token"));
    }

    @Test
    void login_callsService_andReturnsResponse() {
        LoginRequest req = new LoginRequest();
        req.setEmail("a@b.com");
        when(authService.login(req)).thenReturn(Map.of("token", "t2"));

        ResponseEntity<?> resp = authController.login(req);

        assertEquals(200, resp.getStatusCode().value());
        Map body = (Map) resp.getBody();
        assertNotNull(body);
        assertTrue(body.containsKey("token"));
    }
}
