package com.exobytecore.ping.auth;

import com.exobytecore.ping.user.User;
import com.exobytecore.ping.user.UserDTO;
import com.exobytecore.ping.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final JwtService jwtService;
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;

    public AuthResponse login(String username, String password) {
        User user = userRepository.findByUsername(username)
                .orElse(null);

        if (user == null || !BCrypt.checkpw(password, user.getPassword())) {
            throw new RuntimeException("Invalid username or password");
        }
        // Create tokens
        Tokens tokens = createTokens(user);

        refreshTokenRepository.save(tokens.refreshEntity);
        return new AuthResponse(tokens.access, tokens.refresh);
    }

    @Transactional
    public AuthResponse refresh(String refreshToken) {
        RefreshToken tokenEntity = refreshTokenRepository.findById(refreshToken)
                .orElse(null);

        if (tokenEntity == null || tokenEntity.getExpiryDate().isBefore(Instant.now())) {
            throw new RuntimeException("Invalid or expired refresh token");
        }
        User user = tokenEntity.getUser();

        Tokens tokens = createTokens(user);

        refreshTokenRepository.delete(tokenEntity);
        refreshTokenRepository.save(tokens.refreshEntity);
        return new AuthResponse(tokens.access, tokens.refresh);
    }

    public LogoutResponse logout(String refreshToken) {
        refreshTokenRepository.findById(refreshToken)
                .ifPresent(refreshTokenRepository::delete);
        return new LogoutResponse("Logged out successfully", Instant.now());
    }

    @Transactional
    public RegisterResponse register(String username, String password, String email) {
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Username already exists");
        }
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists");
        }
        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
        User user = User.builder()
                .username(username)
                .password(hashedPassword)
                .email(email)
                .role("USER")
                .build();
        userRepository.save(user);
        UserDTO userDTO = new UserDTO(user.getUsername(), user.getEmail(), user.getRole());
        return new RegisterResponse("User registered successfully", Instant.now(), userDTO);
    }

    public ResetPasswordResponse resetPassword(String username, String newPassword) {
        User user = userRepository.findByUsername(username)
                .orElse(null);
        if (user == null) {
            throw new RuntimeException("User not found");
        }
        String hashedPassword = BCrypt.hashpw(newPassword, BCrypt.gensalt());
        user.setPassword(hashedPassword);
        userRepository.save(user);
        return new ResetPasswordResponse("Password reset successfully", Instant.now());
    }

    /**
     * Get the currently authenticated user.
     *
     * @return The authenticated user.
     * @throws RuntimeException If no user is authenticated.
     */
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || authentication.getName() == null) {
            throw new RuntimeException("No authenticated user found");
        }

        String username = authentication.getName();

        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Invalid username in authentication"));
    }

    private Tokens createTokens(User user) {
        String accessToken = jwtService.generateAccessToken(user.getUsername(), Map.of("role", user.getRole()));
        String refreshToken = jwtService.generateRefreshToken(user.getUsername());
        RefreshToken refreshTokenEntity = RefreshToken.builder()
                .token(refreshToken)
                .user(user)
                .expiryDate(Instant.now().plusSeconds(jwtService.getRefreshTokenValiditySeconds())) // 7 days
                .createdAt(Instant.now())
                .build();

        return new Tokens(accessToken, refreshToken, refreshTokenEntity);
    }

    // Records
    public record AuthResponse(String accessToken, String refreshToken) {
    }

    public record LogoutResponse(String message, Instant timestamp) {
    }

    public record RegisterResponse(String message, Instant timestamp, UserDTO user) {
    }

    public record ResetPasswordResponse(String message, Instant timestamp) {
    }

    private record Tokens(String access, String refresh, RefreshToken refreshEntity) {
    }
}
