package com.example.commonsystem.auth.dto;

import java.util.List;
import com.example.commonsystem.menu.dto.MenuNode;

public record MeResponse(
        UserSummary user,
        List<MenuNode> menus
) {}
