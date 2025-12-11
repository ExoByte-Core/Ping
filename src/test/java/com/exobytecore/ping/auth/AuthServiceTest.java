package com.exobytecore.ping.auth;

import com.exobytecore.ping.user.User;
import com.exobytecore.ping.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.bcrypt.BCrypt;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class AuthServiceTest {
    @Mock
    private JwtService jwtService;
    @Mock
    private RefreshTokenRepository refreshTokenRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AuthService authService;

    private final String username = "testuser";
    private final String rawPassword = "password";
    private final String hashedPassword = BCrypt.hashpw(rawPassword, BCrypt.gensalt());

    private final User testUser = User.builder()
            .username(username)
            .password(hashedPassword)
            .email("test@example.com")
            .role("USER")
            .build();

    private final RefreshToken refreshToken = RefreshToken.builder()
            .token("refresh-token")
            .user(testUser)
            .expiryDate(Instant.now().plusSeconds(3600))
            .createdAt(Instant.now())
            .build();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Nested
    class When_logging_in {

        @Test
        void expect_login_to_succeed() {
            // Arrange
            when(userRepository.findByUsername(username)).thenReturn(Optional.ofNullable(testUser));
            when(jwtService.generateAccessToken(eq(username), any(Map.class))).thenReturn("access-token");
            when(jwtService.generateRefreshToken(username)).thenReturn("refresh-token");

            // Act
            var response = authService.login(username, rawPassword);

            // Assert
            assertEquals("access-token", response.accessToken());
            assertEquals("refresh-token", response.refreshToken());

            verify(refreshTokenRepository).save(any(RefreshToken.class));
        }

        @Test
        void expect_login_to_fail_with_invalid_password() {
            // Arrange
            when(userRepository.findByUsername(username)).thenReturn(Optional.ofNullable(testUser));

            // Act & Assert
            assertThrows(RuntimeException.class, () -> authService.login(username, "invalid-password"));
        }

        @Test
        void expect_login_to_fail_with_invalid_username() {
            // Arrange
            when(userRepository.findByUsername(username)).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(RuntimeException.class, () -> authService.login(username, rawPassword));
        }
    }

    @Nested
    class When_refreshing_tokens {

        @Test
        void expect_refresh_to_succeed() {
            // Arrange
            when(refreshTokenRepository.findById("refresh-token"))
                    .thenReturn(Optional.ofNullable(refreshToken));
            when(jwtService.generateAccessToken(eq(username), any(Map.class))).thenReturn("access-token");
            when(jwtService.generateRefreshToken(username)).thenReturn("new-refresh-token");

            // Act
            var response = authService.refresh("refresh-token");

            // Assert
            assertEquals("access-token", response.accessToken());
            assertEquals("new-refresh-token", response.refreshToken());

            verify(refreshTokenRepository).delete(refreshToken);
            verify(refreshTokenRepository).save(any(RefreshToken.class));
        }

        @Test
        void expect_refresh_to_fail_with_invalid_token() {
            // Arrange
            when(refreshTokenRepository.findById("invalid-token"))
                    .thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(RuntimeException.class, () -> authService.refresh("invalid-token"));
        }

        @Test
        void expect_refresh_to_fail_with_expired_token() {
            // Arrange
            RefreshToken expiredToken = RefreshToken.builder()
                    .token("expired-token")
                    .user(testUser)
                    .expiryDate(Instant.now().minusSeconds(3600))
                    .createdAt(Instant.now().minusSeconds(7200))
                    .build();

            when(refreshTokenRepository.findById("expired-token"))
                    .thenReturn(Optional.ofNullable(expiredToken));

            // Act & Assert
            assertThrows(RuntimeException.class, () -> authService.refresh("expired-token"));
        }
    }

    @Test
    void expect_logout_to_succeed() {
        // Arrange
        when(refreshTokenRepository.findById("refresh-token"))
                .thenReturn(Optional.ofNullable(refreshToken));

        // Act
        var response = authService.logout("refresh-token");

        // Assert
        assertEquals("Logged out successfully", response.message());

        verify(refreshTokenRepository).delete(refreshToken);
    }

    @Nested
    class When_registering {
        private final String newUsername = "new-user";
        private final String newPassword = "password";
        private final String newEmail = "email@example.com";

        @Test
        void expect_register_to_succeed() {
            // Arrange
            when(userRepository.existsByUsername(newUsername)).thenReturn(false);
            when(userRepository.existsByEmail(newEmail)).thenReturn(false);

            // Act
            var response = authService.register(newUsername, newPassword, newEmail);

            // Assert
            assertEquals("User registered successfully", response.message());
            assertEquals(newUsername, response.user().username());
            assertEquals(newEmail, response.user().email());

            verify(userRepository).existsByUsername(newUsername);
            verify(userRepository).save(any(User.class));
        }

        @Test
        void expect_register_to_fail_with_existing_username() {
            // Arrange
            when(userRepository.existsByUsername(newUsername)).thenReturn(true);

            // Act & Assert
            assertThrows(RuntimeException.class, () -> authService.register(newUsername, newPassword, newEmail));
        }

        @Test
        void expect_register_to_fail_with_existing_email() {
            // Arrange
            when(userRepository.existsByUsername(newUsername)).thenReturn(false);
            when(userRepository.existsByEmail(newEmail)).thenReturn(true);

            // Act & Assert
            assertThrows(RuntimeException.class, () -> authService.register(newUsername, newPassword, newEmail));
        }
    }

    @Nested
    class When_resetting_password {
        private final String newPassword = "password";

        @Test
        void expect_reset_password_to_succeed() {
            // Arrange
            when(userRepository.findByUsername(username)).thenReturn(Optional.ofNullable(testUser));

            // Act
            var response = authService.resetPassword(username, newPassword);

            // Assert
            assertEquals("Password reset successfully", response.message());

            verify(userRepository).save(any(User.class));
        }

        @Test
        void expect_reset_to_fail_when_user_not_found() {
            // Arrange
            when(userRepository.findByUsername(username)).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(RuntimeException.class, () -> authService.resetPassword(username, newPassword));
        }
    }
}

