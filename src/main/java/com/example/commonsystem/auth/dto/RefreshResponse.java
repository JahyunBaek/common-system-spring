package com.example.commonsystem.auth.dto;

import java.time.Instant;

public record RefreshResponse(
        String accessToken,
        Instant accessExpiresAt
) {}
