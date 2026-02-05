package com.alten.back.service;

import com.alten.back.model.User;
import com.alten.back.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService service;

    @Test
    void loadUserByUsername_existing_returnsUserDetails() {
        User u = new User();
        u.setEmail("a@b.com");
        u.setPassword("pwd");

        when(userRepository.findByEmail("a@b.com")).thenReturn(Optional.of(u));

        UserDetails ud = service.loadUserByUsername("a@b.com");

        assertNotNull(ud);
        assertEquals("a@b.com", ud.getUsername());
    }

    @Test
    void loadUserByUsername_missing_throws() {
        when(userRepository.findByEmail("x@x.com")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername("x@x.com"));
    }
}
