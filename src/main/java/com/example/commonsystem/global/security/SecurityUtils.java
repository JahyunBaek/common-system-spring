package com.example.commonsystem.global.security;

import com.example.commonsystem.auth.security.AuthUser;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {
    private SecurityUtils() {}

    public static AuthUser currentUserOrNull() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return null;
        Object principal = auth.getPrincipal();
        if (principal instanceof AuthUser u) return u;
        return null;
    }

    public static AuthUser requireUser() {
        AuthUser u = currentUserOrNull();
        if (u == null) throw new IllegalStateException("No authenticated user in context");
        return u;
    }

    public static boolean isAdmin(AuthUser u) {
        return u != null && "ADMIN".equalsIgnoreCase(u.roleCode());
    }
}
