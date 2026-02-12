package com.example.commonsystem.bbs.dto;

import jakarta.validation.constraints.NotBlank;

public record CommentCreateRequest(
        Long parentCommentId,
        @NotBlank String content
) {}
