package com.example.commonsystem.auth.dto;

import java.time.Instant;

public record LoginResponse(
        String accessToken,
        Instant accessExpiresAt,
        UserSummary user
) {}
