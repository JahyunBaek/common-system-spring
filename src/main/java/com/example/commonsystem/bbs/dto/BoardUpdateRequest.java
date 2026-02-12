package com.example.commonsystem.bbs.dto;

public record BoardUpdateRequest(
        String boardName,
        String description,
        boolean useYn
) {}
