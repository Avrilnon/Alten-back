package com.alten.back.service;

import com.alten.back.dto.LoginRequest;
import com.alten.back.dto.RegisterRequest;
import com.alten.back.model.User;
import com.alten.back.repository.UserRepository;
import com.alten.back.utils.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

    @Test
    void register_newEmail_savesUserAndReturnsToken() {
        String email = "new@example.com";

        RegisterRequest req = new RegisterRequest();
        req.setUsername("newuser");
        req.setFirstname("New");
        req.setEmail(email);
        req.setPassword("password123");

        when(userRepository.existsByEmail(email)).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPwd");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setId(1L);
            return u;
        });
        when(jwtUtil.generateToken(email)).thenReturn("token-abc");

        Map<String, String> response = authService.register(req);

        assertNotNull(response);
        assertEquals("token-abc", response.get("token"));
        assertEquals(email, response.get("email"));
        assertEquals("Registration successful", response.get("message"));

        verify(passwordEncoder).encode("password123");
        verify(userRepository).save(any(User.class));
        verify(jwtUtil).generateToken(email);
    }

    @Test
    void register_existingEmail_throwsException() {
        String email = "existing@example.com";
        RegisterRequest req = new RegisterRequest();
        req.setUsername("u");
        req.setFirstname("F");
        req.setEmail(email);
        req.setPassword("p");

        when(userRepository.existsByEmail(email)).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> authService.register(req));
        assertTrue(ex.getMessage().toLowerCase().contains("email already"));

        verify(userRepository, never()).save(any());
    }

    @Test
    void login_validCredentials_returnsJwt() {
        String email = "login@example.com";
        LoginRequest req = new LoginRequest();
        req.setEmail(email);
        req.setPassword("pwd");

        Authentication authMock = mock(Authentication.class);
        when(authenticationManager.authenticate(any())).thenReturn(authMock);
        when(jwtUtil.generateToken(email)).thenReturn("jwt-token");

        Map<String, String> res = authService.login(req);

        assertNotNull(res);
        assertEquals("jwt-token", res.get("token"));
        assertEquals(email, res.get("email"));
        assertEquals("Login successful", res.get("message"));

        verify(authenticationManager).authenticate(any());
        verify(jwtUtil).generateToken(email);
    }

    @Test
    void login_invalidCredentials_throwsRuntimeException() {
        String email = "bad@example.com";
        LoginRequest req = new LoginRequest();
        req.setEmail(email);
        req.setPassword("wrong");

        when(authenticationManager.authenticate(any())).thenThrow(new AuthenticationException("bad") {});

        RuntimeException ex = assertThrows(RuntimeException.class, () -> authService.login(req));
        assertTrue(ex.getMessage().toLowerCase().contains("invalid"));

        verify(jwtUtil, never()).generateToken(any());
    }
}
