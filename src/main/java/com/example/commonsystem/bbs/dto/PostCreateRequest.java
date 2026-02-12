package com.example.commonsystem.bbs.dto;

import jakarta.validation.constraints.NotBlank;

public record PostCreateRequest(
        @NotBlank String title,
        @NotBlank String content,
        boolean notice
) {}
