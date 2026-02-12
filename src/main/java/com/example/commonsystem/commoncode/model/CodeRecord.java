package com.example.commonsystem.commoncode.model;

public record CodeRecord(
        String groupCode,
        String code,
        String value,
        boolean useYn,
        int sortOrder,
        String description
) {}
