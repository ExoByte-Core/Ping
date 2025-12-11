package com.exobytecore.ping.user;

import com.exobytecore.ping.auth.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository repository;
    private final AuthService authService;

    public UserDTO whoami() {
        return authService.getCurrentUser().toDTO();
    }
}
