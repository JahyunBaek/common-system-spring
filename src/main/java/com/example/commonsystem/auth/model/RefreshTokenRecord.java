package com.example.commonsystem.auth.model;

import java.time.Instant;

public record RefreshTokenRecord(
        long tokenId,
        long userId,
        String tokenHash,
        Instant expiresAt
) {}
