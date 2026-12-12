package com.smartlostfound.service;

import com.smartlostfound.dto.request.*;
import com.smartlostfound.dto.response.AuthResponse;
import com.smartlostfound.dto.response.UserDto;
import com.smartlostfound.entity.Role;
import com.smartlostfound.entity.User;
import com.smartlostfound.exception.BadRequestException;
import com.smartlostfound.exception.ConflictException;
import com.smartlostfound.repository.UserRepository;
import com.smartlostfound.security.JwtTokenProvider;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuditLogService auditLogService;
    private final NotificationService notificationService;
    private final EmailNotificationService emailNotificationService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtTokenProvider jwtTokenProvider,
                       AuditLogService auditLogService,
                       NotificationService notificationService,
                       EmailNotificationService emailNotificationService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.auditLogService = auditLogService;
        this.notificationService = notificationService;
        this.emailNotificationService = emailNotificationService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("An account with this email already exists");
        }

        User user = new User();
        user.setFullName(request.getFullName().trim());
        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhone(request.getPhone() != null ? request.getPhone().trim() : null);
        user.setDepartment(request.getDepartment() != null ? request.getDepartment().trim() : null);
        user.setRole(Role.USER);
        user.setActive(true);

        User saved = userRepository.save(user);
        auditLogService.log(saved, "USER_REGISTERED", "User", saved.getId(),
                "Registered new account for " + saved.getEmail());
        notificationService.notifyUser(
                saved,
                "Welcome to Smart Lost & Found",
                "Your account is active. You can report lost items, register found items, and track claims.",
                "ACCOUNT_CREATED",
                null
        );

        String token = jwtTokenProvider.generateTokenForEmail(saved.getEmail(), saved.getRole().name());
        return new AuthResponse(token, UserDto.from(saved));
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.getPassword())
        );

        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new BadRequestException("Invalid email or password"));

        String token = jwtTokenProvider.generateToken(authentication);
        auditLogService.log(user, "USER_LOGIN", "User", user.getId(), "User logged in");
        return new AuthResponse(token, UserDto.from(user));
    }

    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        userRepository.findByEmailIgnoreCase(request.getEmail().trim()).ifPresent(user -> {
            String resetToken = UUID.randomUUID().toString();
            user.setResetToken(resetToken);
            user.setResetTokenExpiry(LocalDateTime.now().plusMinutes(30));
            userRepository.save(user);

            emailNotificationService.sendEmail(
                    user.getEmail(),
                    "Password Reset Request",
                    "Use the following token within 30 minutes to reset your password: " + resetToken
            );
            auditLogService.log(user, "PASSWORD_RESET_REQUESTED", "User", user.getId(),
                    "Password reset requested");
        });
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        User user = userRepository.findByResetToken(request.getToken().trim())
                .orElseThrow(() -> new BadRequestException("Invalid or expired password reset token"));

        if (user.getResetTokenExpiry() == null || user.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Password reset token has expired");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        userRepository.save(user);

        auditLogService.log(user, "PASSWORD_RESET_COMPLETED", "User", user.getId(),
                "Password successfully reset");
    }

    @Transactional(readOnly = true)
    public UserDto getProfile(User user) {
        return UserDto.from(user);
    }

    @Transactional
    public UserDto updateProfile(User user, UpdateProfileRequest request) {
        user.setFullName(request.getFullName().trim());
        user.setPhone(request.getPhone() != null ? request.getPhone().trim() : null);
        user.setDepartment(request.getDepartment() != null ? request.getDepartment().trim() : null);
        User updated = userRepository.save(user);
        auditLogService.log(updated, "PROFILE_UPDATED", "User", updated.getId(),
                "Updated profile information");
        return UserDto.from(updated);
    }

    @Transactional
    public void changePassword(User user, ChangePasswordRequest request) {
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new BadRequestException("Current password is incorrect");
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        auditLogService.log(user, "PASSWORD_CHANGED", "User", user.getId(),
                "User changed account password");
    }
}
