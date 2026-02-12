package com.example.commonsystem.auth.dto;

public record UserSummary(
        long userId,
        String username,
        String displayName,
        String roleCode
) {}
