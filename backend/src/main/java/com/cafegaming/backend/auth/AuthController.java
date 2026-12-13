package com.cafegaming.backend.auth;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final AuthSessionStore sessions;

    public AuthController(AuthService authService, AuthSessionStore sessions) {
        this.authService = authService;
        this.sessions = sessions;
    }

    @PostMapping("/login")
    public AuthService.AuthResult login(@RequestBody AuthRequest request) {
        return authService.login(request);
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> register(@RequestBody CustomerRegistrationRequest request) {
        authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Customer account created. You can now log in."));
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(@RequestHeader(value = "Authorization", required = false) String authorization) {
        String token = tokenFrom(authorization);
        if (token != null) sessions.revoke(token);
        return ResponseEntity.ok(Map.of("message", "Logged out."));
    }

    private String tokenFrom(String header) {
        return header != null && header.startsWith("Bearer ") ? header.substring(7) : null;
    }
}
