package com.motoshop.service;

import com.motoshop.dto.RegisterRequest;
import com.motoshop.exception.DuplicateEmailException;
import com.motoshop.model.entity.User;
import com.motoshop.model.enums.Role;
import com.motoshop.repository.UserRepository;
import com.motoshop.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit test cho AuthServiceImpl.
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        authService = new AuthServiceImpl(userRepository, passwordEncoder);
    }

    @Test
    void registerCustomerSuccessAssignsCustomerRoleAndEncodesPassword() {
        RegisterRequest req = validRequest();
        when(userRepository.existsByEmail("khach@motoshop.vn")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("$2a$10$encoded");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User saved = authService.registerCustomer(req);

        assertEquals("khach@motoshop.vn", saved.getEmail());
        assertEquals("$2a$10$encoded", saved.getPasswordHash());
        assertEquals(Role.CUSTOMER, saved.getRole());
        assertTrue(saved.isEnabled());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void registerCustomerThrowsWhenEmailAlreadyExists() {
        RegisterRequest req = validRequest();
        when(userRepository.existsByEmail("khach@motoshop.vn")).thenReturn(true);

        assertThrows(DuplicateEmailException.class, () -> authService.registerCustomer(req));
        verify(userRepository, never()).save(any());
    }

    @Test
    void registerCustomerThrowsWhenConfirmPasswordMismatches() {
        RegisterRequest req = validRequest();
        req.setConfirmPassword("different");

        assertThrows(IllegalArgumentException.class, () -> authService.registerCustomer(req));
        verify(userRepository, never()).save(any());
    }

    private RegisterRequest validRequest() {
        RegisterRequest req = new RegisterRequest();
        req.setFullName("Nguyễn Văn Khách");
        req.setEmail("Khach@motoshop.vn");
        req.setPhone("0912345678");
        req.setPassword("secret123");
        req.setConfirmPassword("secret123");
        return req;
    }
}
