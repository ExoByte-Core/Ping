package com.exobytecore.ping.auth;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @RequestMapping("/login")
    public AuthService.AuthResponse login(@RequestBody LoginRequest request) {
        return authService.login(request.username, request.password);
    }

    @RequestMapping("/refresh")
    public AuthService.AuthResponse refresh(@RequestBody RefreshRequest request) {
        return authService.refresh(request.refreshToken);
    }

    @RequestMapping("/logout")
    public AuthService.LogoutResponse logout(@RequestBody LogoutRequest request) {
        return authService.logout(request.refreshToken);
    }

    @RequestMapping("/register")
    public AuthService.RegisterResponse register(@RequestBody RegisterRequest request) {
        return authService.register(request.username, request.password, request.email);
    }

    @RequestMapping("/reset-password")
    public AuthService.ResetPasswordResponse resetPassword(@RequestBody ResetPasswordRequest request) {
        return authService.resetPassword(request.username, request.password);
    }

    // Record Requests
    public record LoginRequest(String username, String password) {
    }

    public record RefreshRequest(String refreshToken) {
    }

    public record LogoutRequest(String refreshToken) {
    }

    public record RegisterRequest(String username, String password, String email) {
    }

    public record ResetPasswordRequest(String username, String password) {
    }
}
