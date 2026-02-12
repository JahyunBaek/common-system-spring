package com.example.commonsystem.menu.controller;

import com.example.commonsystem.global.dto.ApiResponse;
import com.example.commonsystem.global.security.SecurityUtils;
import com.example.commonsystem.menu.dto.MenuNode;
import com.example.commonsystem.menu.service.MenuService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/menus")
public class MenuController {

    private final MenuService menuService;

    public MenuController(MenuService menuService) {
        this.menuService = menuService;
    }

    @GetMapping("/me")
    public ApiResponse<List<MenuNode>> myMenus() {
        var u = SecurityUtils.requireUser();
        return ApiResponse.ok(menuService.getMenusForUser(u));
    }
}
