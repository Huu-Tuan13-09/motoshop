package com.motoshop.service.impl;

import com.motoshop.config.JwtService;
import com.motoshop.dto.AuthResponse;
import com.motoshop.dto.ChangePasswordRequest;
import com.motoshop.dto.ForgotPasswordRequest;
import com.motoshop.dto.LoginRequest;
import com.motoshop.dto.RegisterRequest;
import com.motoshop.dto.ResetPasswordRequest;
import com.motoshop.dto.UpdateProfileRequest;
import com.motoshop.dto.UserDto;
import com.motoshop.exception.DuplicateEmailException;
import com.motoshop.exception.ResourceNotFoundException;
import com.motoshop.model.entity.PasswordResetToken;
import com.motoshop.model.entity.User;
import com.motoshop.model.enums.Role;
import com.motoshop.pattern.structural.bridge.EmailChannel;
import com.motoshop.repository.PasswordResetTokenRepository;
import com.motoshop.repository.UserRepository;
import com.motoshop.service.AuthService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;

/**
 * Cai dat nghiep vu dang ky, dang nhap JWT va dat lai mat khau bang token bao mat qua Email.
 */
@Service
public class AuthServiceImpl implements AuthService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository resetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final EmailChannel emailChannel;
    private final long resetTokenMinutes;
    private final String frontendBaseUrl;

    public AuthServiceImpl(
            UserRepository userRepository,
            PasswordResetTokenRepository resetTokenRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            EmailChannel emailChannel,
            @Value("${motoshop.security.reset-token-minutes:15}") long resetTokenMinutes,
            @Value("${motoshop.security.frontend-base-url:http://localhost:5173}") String frontendBaseUrl) {
        this.userRepository = userRepository;
        this.resetTokenRepository = resetTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.emailChannel = emailChannel;
        this.resetTokenMinutes = resetTokenMinutes;
        this.frontendBaseUrl = frontendBaseUrl;
    }

    @Override
    @Transactional
    public User registerCustomer(RegisterRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("Mật khẩu xác nhận không khớp");
        }
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateEmailException("Email này đã được đăng ký");
        }

        User user = new User();
        user.setFullName(request.getFullName().trim());
        user.setEmail(normalizedEmail);
        user.setPhone(request.getPhone().trim());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.CUSTOMER);
        user.setEnabled(true);
        User saved = userRepository.save(user);

        emailChannel.send(
                saved,
                "Chào mừng đến với MotoShop",
                "Xin chào " + saved.getFullName() + ", tài khoản MotoShop của bạn đã được tạo thành công."
        );
        return saved;
    }

    @Override
    @Transactional
    public AuthResponse registerAndAuthenticate(RegisterRequest request) {
        User saved = registerCustomer(request);
        String token = jwtService.generateToken(saved.getEmail(), saved.getRole().name());
        return new AuthResponse(token, "Bearer", jwtService.getExpirationSeconds(), toDto(saved));
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.password())
        );
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản."));
        String token = jwtService.generateToken(user.getEmail(), user.getRole().name());
        return new AuthResponse(token, "Bearer", jwtService.getExpirationSeconds(), toDto(user));
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto getCurrentUser(String email) {
        User user = userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản."));
        return toDto(user);
    }

    @Override
    @Transactional
    public UserDto updateProfile(String email, UpdateProfileRequest request) {
        User user = userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản."));
        user.setFullName(request.fullName().trim());
        user.setPhone(request.phone().trim());
        return toDto(userRepository.save(user));
    }

    @Override
    @Transactional
    public void changePassword(String email, ChangePasswordRequest request) {
        if (!request.newPassword().equals(request.confirmPassword())) {
            throw new IllegalArgumentException("Mật khẩu xác nhận không khớp.");
        }
        User user = userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản."));
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Mật khẩu hiện tại không đúng.");
        }
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void requestPasswordReset(ForgotPasswordRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        userRepository.findByEmail(normalizedEmail).ifPresent(user -> {
            byte[] randomBytes = new byte[32];
            SECURE_RANDOM.nextBytes(randomBytes);
            String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);

            PasswordResetToken entity = new PasswordResetToken();
            entity.setUser(user);
            entity.setTokenHash(sha256Hex(rawToken));
            entity.setExpiresAt(LocalDateTime.now().plusMinutes(resetTokenMinutes));
            resetTokenRepository.save(entity);

            String resetLink = frontendBaseUrl + "/reset-password?token=" + rawToken;
            emailChannel.send(
                    user,
                    "Yêu cầu đặt lại mật khẩu MotoShop",
                    "Vui lòng truy cập liên kết sau để đặt lại mật khẩu (hiệu lực " + resetTokenMinutes + " phút): " + resetLink
            );
        });
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        if (!request.newPassword().equals(request.confirmPassword())) {
            throw new IllegalArgumentException("Mật khẩu xác nhận không khớp.");
        }
        String hash = sha256Hex(request.token().trim());
        PasswordResetToken tokenEntity = resetTokenRepository.findByTokenHash(hash)
                .orElseThrow(() -> new IllegalArgumentException("Mã đặt lại mật khẩu không hợp lệ."));
        if (tokenEntity.getUsedAt() != null) {
            throw new IllegalArgumentException("Mã đặt lại mật khẩu đã được sử dụng.");
        }
        if (tokenEntity.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Mã đặt lại mật khẩu đã hết hạn.");
        }

        User user = tokenEntity.getUser();
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);

        tokenEntity.setUsedAt(LocalDateTime.now());
        resetTokenRepository.save(tokenEntity);
    }

    private UserDto toDto(User user) {
        return new UserDto(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getPhone(),
                user.getRole(),
                user.isEnabled()
        );
    }

    public static String sha256Hex(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 unavailable", ex);
        }
    }
}
