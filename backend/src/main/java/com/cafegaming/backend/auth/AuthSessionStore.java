package com.cafegaming.backend.auth;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class AuthSessionStore {
    public record Principal(String role, Long id, String name, Instant expiresAt) {}
    private final Map<String, Principal> sessions = new ConcurrentHashMap<>();

    public String create(String role, Long id, String name) {
        String token = UUID.randomUUID().toString();
        sessions.put(token, new Principal(role, id, name, Instant.now().plusSeconds(60 * 60 * 12)));
        return token;
    }

    public Principal find(String token) {
        Principal principal = sessions.get(token);
        if (principal == null) return null;
        if (principal.expiresAt().isBefore(Instant.now())) {
            sessions.remove(token);
            return null;
        }
        return principal;
    }

    public void revoke(String token) { sessions.remove(token); }
}
