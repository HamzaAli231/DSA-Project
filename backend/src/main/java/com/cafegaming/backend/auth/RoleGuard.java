package com.cafegaming.backend.auth;

import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
public class RoleGuard {
    private final AuthSessionStore sessions;
    public RoleGuard(AuthSessionStore sessions) { this.sessions = sessions; }

    public AuthSessionStore.Principal require(String... allowedRoles) {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        String header = attrs == null ? null : attrs.getRequest().getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer "))
            throw new SecurityException("Login required. Send Authorization: Bearer <token>.");
        AuthSessionStore.Principal principal = sessions.find(header.substring(7));
        if (principal == null) throw new SecurityException("Session expired or invalid. Please log in again.");
        String actualRole = principal.role() == null ? "" : principal.role().trim();
        for (String role : allowedRoles) {
            if (role != null && role.trim().equalsIgnoreCase(actualRole)) return principal;
        }
        throw new SecurityException("You do not have permission to perform this action.");
    }
}
