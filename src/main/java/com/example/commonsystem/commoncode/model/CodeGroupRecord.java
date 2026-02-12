package com.example.commonsystem.commoncode.model;

public record CodeGroupRecord(
        String groupCode,
        String groupName,
        String description,
        boolean useYn,
        int sortOrder
) {}
