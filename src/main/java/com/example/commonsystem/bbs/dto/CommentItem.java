package com.example.commonsystem.bbs.dto;

import java.time.Instant;

public record CommentItem(
        long commentId,
        long postId,
        Long parentCommentId,
        String content,
        boolean deleted,
        String authorName,
        long createdBy,
        Instant createdAt
) {}
