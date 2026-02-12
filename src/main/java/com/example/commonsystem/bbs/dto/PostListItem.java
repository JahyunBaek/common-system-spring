package com.example.commonsystem.bbs.dto;

import java.time.Instant;

public record PostListItem(
        long postId,
        long boardId,
        String title,
        int viewCount,
        boolean notice,
        String authorName,
        Instant createdAt
) {}
