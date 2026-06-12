package com.lifelink.service;

import com.lifelink.crypto.JwtTokenProvider;
import com.lifelink.dto.request.LoginRequest;
import com.lifelink.dto.request.RegisterRequest;
import com.lifelink.dto.response.AuthResponse;
import com.lifelink.entity.Donor;
import com.lifelink.entity.RefreshToken;
import com.lifelink.entity.User;
import com.lifelink.exception.ApiException;
import com.lifelink.model.enums.AuditAction;
import com.lifelink.model.enums.Role;
import com.lifelink.repository.DonorRepository;
import com.lifelink.repository.RefreshTokenRepository;
import com.lifelink.repository.UserRepository;
import com.lifelink.security.UserPrincipal;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final int LOCK_MINUTES = 15;

    private final UserRepository userRepository;
    private final DonorRepository donorRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;
    private final EmailService emailService;
    private final AuditService auditService;
    private final Environment environment;

    @Transactional
    public void register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ApiException("Email already registered", HttpStatus.CONFLICT);
        }
        if (request.getRole() == Role.ADMIN) {
            throw new ApiException("Cannot register as admin", HttpStatus.BAD_REQUEST);
        }

        String token = UUID.randomUUID().toString();
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .phone(request.getPhone())
                .city(request.getCity())
                .bloodGroup(request.getBloodGroup())
                .age(String.valueOf(request.getAge()))
                .verificationToken(token)
                .verificationTokenExpiry(LocalDateTime.now().plusHours(24))
                .build();
        user = userRepository.save(user);

        if (java.util.Arrays.asList(environment.getActiveProfiles()).contains("dev")) {
            user.setVerified(true);
            user.setVerificationToken(null);
            user.setVerificationTokenExpiry(null);
            userRepository.save(user);
        }

        if (user.getRole() == Role.DONOR) {
            donorRepository.save(Donor.builder().userId(user.getId()).build());
        }

        emailService.sendVerificationEmail(user.getEmail(), token);
    }

    @Transactional
    public AuthResponse login(LoginRequest request, HttpServletResponse response) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ApiException("Invalid credentials", HttpStatus.UNAUTHORIZED));

        if (user.getLockUntil() != null && user.getLockUntil().isAfter(LocalDateTime.now())) {
            throw new ApiException("Account is locked. Try again later.", HttpStatus.LOCKED);
        }

        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
            UserPrincipal principal = (UserPrincipal) auth.getPrincipal();

            user.setFailedAttempts(0);
            user.setLocked(false);
            user.setLockUntil(null);
            userRepository.save(user);

            auditService.log(AuditAction.LOGIN, user.getId(), user.getId(), "users");
            return issueTokens(user, response);
        } catch (Exception e) {
            handleFailedLogin(user);
            throw new ApiException("Invalid credentials", HttpStatus.UNAUTHORIZED);
        }
    }

    @Transactional
    public AuthResponse refreshToken(String refreshTokenValue, HttpServletResponse response) {
        RefreshToken stored = refreshTokenRepository.findAll().stream()
                .filter(t -> !t.isRevoked() && t.getExpiresAt().isAfter(LocalDateTime.now()))
                .filter(t -> passwordEncoder.matches(refreshTokenValue, t.getTokenHash()))
                .findFirst()
                .orElseThrow(() -> new ApiException("Invalid refresh token", HttpStatus.UNAUTHORIZED));

        User user = userRepository.findById(stored.getUserId())
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.UNAUTHORIZED));

        stored.setRevoked(true);
        refreshTokenRepository.save(stored);
        return issueTokens(user, response);
    }

    @Transactional
    public void logout(Long userId, String refreshTokenValue, HttpServletResponse response) {
        if (refreshTokenValue != null) {
            refreshTokenRepository.findAll().stream()
                    .filter(t -> t.getUserId().equals(userId) && !t.isRevoked())
                    .filter(t -> passwordEncoder.matches(refreshTokenValue, t.getTokenHash()))
                    .forEach(t -> {
                        t.setRevoked(true);
                        refreshTokenRepository.save(t);
                    });
        }
        clearRefreshCookie(response);
        auditService.log(AuditAction.LOGOUT, userId, userId, "users");
    }

    @Transactional
    public void verifyEmail(String token) {
        User user = userRepository.findByVerificationToken(token)
                .orElseThrow(() -> new ApiException("Invalid verification token", HttpStatus.BAD_REQUEST));

        if (user.getVerificationTokenExpiry() != null && user.getVerificationTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new ApiException("Verification token expired", HttpStatus.BAD_REQUEST);
        }

        user.setVerified(true);
        user.setVerificationToken(null);
        user.setVerificationTokenExpiry(null);
        userRepository.save(user);
    }

    private AuthResponse issueTokens(User user, HttpServletResponse response) {
        String accessToken = jwtTokenProvider.generateAccessToken(user.getId(), user.getRole());
        String refreshValue = jwtTokenProvider.generateRefreshTokenValue();
        String refreshHash = passwordEncoder.encode(refreshValue);

        refreshTokenRepository.save(RefreshToken.builder()
                .userId(user.getId())
                .tokenHash(refreshHash)
                .expiresAt(LocalDateTime.now().plusDays(jwtTokenProvider.getRefreshTokenExpiryDays()))
                .build());

        setRefreshCookie(response, refreshValue);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .userId(user.getId())
                .role(user.getRole())
                .name(user.getName())
                .build();
    }

    private void handleFailedLogin(User user) {
        int attempts = user.getFailedAttempts() + 1;
        user.setFailedAttempts(attempts);
        if (attempts >= MAX_FAILED_ATTEMPTS) {
            user.setLocked(true);
            user.setLockUntil(LocalDateTime.now().plusMinutes(LOCK_MINUTES));
            emailService.sendAccountLockedEmail(user.getEmail());
            auditService.log(AuditAction.ACCOUNT_LOCKED, user.getId(), user.getId(), "users");
        }
        userRepository.save(user);
    }

    private void setRefreshCookie(HttpServletResponse response, String token) {
        Cookie cookie = new Cookie("refresh_token", token);
        cookie.setHttpOnly(true);
        cookie.setSecure(!java.util.Arrays.asList(environment.getActiveProfiles()).contains("dev"));
        cookie.setPath("/api/auth");
        cookie.setMaxAge((int) (jwtTokenProvider.getRefreshTokenExpiryDays() * 24 * 60 * 60));
        cookie.setAttribute("SameSite", "Strict");
        response.addCookie(cookie);
    }

    private void clearRefreshCookie(HttpServletResponse response) {
        Cookie cookie = new Cookie("refresh_token", "");
        cookie.setHttpOnly(true);
        cookie.setSecure(!java.util.Arrays.asList(environment.getActiveProfiles()).contains("dev"));
        cookie.setPath("/api/auth");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
    }
}
