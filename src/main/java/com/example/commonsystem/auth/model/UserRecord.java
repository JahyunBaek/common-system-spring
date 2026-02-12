package com.example.commonsystem.auth.model;

public record UserRecord(
        long userId,
        String username,
        String passwordHash,
        String displayName,
        String roleCode,
        boolean useYn
) {}
