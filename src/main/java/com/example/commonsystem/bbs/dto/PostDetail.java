package com.example.commonsystem.bbs.dto;

import java.time.Instant;

public record PostDetail(
        long postId,
        long boardId,
        String title,
        String content,
        int viewCount,
        boolean notice,
        long createdBy,
        String authorName,
        Instant createdAt,
        Instant updatedAt
) {}
