package com.example.commonsystem.auth.security;

public record AuthUser(
        long userId,
        String username,
        String roleCode,
        String displayName
) {}
