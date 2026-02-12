package com.example.commonsystem.bbs.dto;

public record BoardCreateRequest(
        String boardCode,
        String boardName,
        String description,
        boolean useYn,
        boolean createMenu,
        Long menuParentId,
        String menuName,
        String icon,
        int menuSortOrder
) {}
