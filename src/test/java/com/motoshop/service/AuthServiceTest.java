package com.motoshop.service;

import com.motoshop.config.JwtService;
import com.motoshop.dto.ForgotPasswordRequest;
import com.motoshop.dto.RegisterRequest;
import com.motoshop.dto.ResetPasswordRequest;
import com.motoshop.exception.DuplicateEmailException;
import com.motoshop.model.entity.PasswordResetToken;
import com.motoshop.model.entity.User;
import com.motoshop.model.enums.Role;
import com.motoshop.pattern.structural.bridge.EmailChannel;
import com.motoshop.repository.PasswordResetTokenRepository;
import com.motoshop.repository.UserRepository;
import com.motoshop.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordResetTokenRepository resetTokenRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private EmailChannel emailChannel;

    private JwtService jwtService;
    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService("bW90b3Nob3AtdGVzdC1qd3Qtc2VjcmV0LWtleS0yMDI2LTY0Ynl0ZXM=", 3600_000L);
        authService = new AuthServiceImpl(
                userRepository,
                resetTokenRepository,
                passwordEncoder,
                authenticationManager,
                jwtService,
                emailChannel,
                15,
                "http://localhost:5173"
        );
    }

    @Test
    void registerCustomerSuccessAssignsCustomerRoleAndEncodesPassword() {
        RegisterRequest req = validRequest();
        when(userRepository.existsByEmail("khach@motoshop.vn")).thenReturn(false);
        when(passwordEncoder.encode("Secret123")).thenReturn("$2a$10$encoded");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User saved = authService.registerCustomer(req);

        assertEquals("khach@motoshop.vn", saved.getEmail());
        assertEquals("$2a$10$encoded", saved.getPasswordHash());
        assertEquals(Role.CUSTOMER, saved.getRole());
        assertTrue(saved.isEnabled());
        verify(userRepository).save(any(User.class));
        verify(emailChannel).send(eq(saved), contains("Chào mừng"), anyString());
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
        req.setConfirmPassword("Different123");

        assertThrows(IllegalArgumentException.class, () -> authService.registerCustomer(req));
        verify(userRepository, never()).save(any());
    }

    @Test
    void forgotAndResetPasswordFlowHashesTokenAndUpdatesPassword() {
        User user = new User();
        user.setId(1L);
        user.setEmail("khach@motoshop.vn");
        when(userRepository.findByEmail("khach@motoshop.vn")).thenReturn(Optional.of(user));
        when(resetTokenRepository.save(any(PasswordResetToken.class))).thenAnswer(inv -> inv.getArgument(0));

        authService.requestPasswordReset(new ForgotPasswordRequest("Khach@motoshop.vn"));

        ArgumentCaptor<String> contentCaptor = ArgumentCaptor.forClass(String.class);
        verify(emailChannel).send(eq(user), contains("đặt lại mật khẩu"), contentCaptor.capture());
        String link = contentCaptor.getValue();
        String rawToken = link.substring(link.indexOf("token=") + 6);

        PasswordResetToken stored = new PasswordResetToken();
        stored.setUser(user);
        stored.setTokenHash(AuthServiceImpl.sha256Hex(rawToken));
        stored.setExpiresAt(LocalDateTime.now().plusMinutes(10));

        when(resetTokenRepository.findByTokenHash(AuthServiceImpl.sha256Hex(rawToken)))
                .thenReturn(Optional.of(stored));
        when(passwordEncoder.encode("NewPass123")).thenReturn("$2a$10$newHash");

        authService.resetPassword(new ResetPasswordRequest(rawToken, "NewPass123", "NewPass123"));

        assertEquals("$2a$10$newHash", user.getPasswordHash());
        assertNotNull(stored.getUsedAt());
        verify(userRepository).save(user);
    }

    private RegisterRequest validRequest() {
        RegisterRequest req = new RegisterRequest();
        req.setFullName("Nguyễn Văn Khách");
        req.setEmail("Khach@motoshop.vn");
        req.setPhone("0912345678");
        req.setPassword("Secret123");
        req.setConfirmPassword("Secret123");
        return req;
    }
}
