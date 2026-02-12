package com.example.commonsystem.menu.controller;

import com.example.commonsystem.global.dto.ApiResponse;
import com.example.commonsystem.menu.dto.MenuNode;
import com.example.commonsystem.menu.model.MenuRecord;
import com.example.commonsystem.menu.service.MenuService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/menus")
public class AdminMenuController {

    private final MenuService menuService;

    public AdminMenuController(MenuService menuService) {
        this.menuService = menuService;
    }

    @GetMapping
    public ApiResponse<List<MenuNode>> tree() {
        return ApiResponse.ok(menuService.getAllMenusTree());
    }

    @PostMapping
    public ApiResponse<MenuRecord> create(@RequestBody MenuRecord record) {
        return ApiResponse.ok(menuService.create(record));
    }

    @PutMapping("/{menuId}")
    public ApiResponse<Void> update(@PathVariable long menuId, @RequestBody MenuRecord record) {
        record.setMenuId(menuId);
        menuService.update(record);
        return ApiResponse.ok();
    }

    @DeleteMapping("/{menuId}")
    public ApiResponse<Void> delete(@PathVariable long menuId) {
        menuService.delete(menuId);
        return ApiResponse.ok();
    }

    @PutMapping("/reorder")
    public ApiResponse<Void> reorder(@RequestBody List<MenuService.ReorderItem> items) {
        menuService.reorder(items);
        return ApiResponse.ok();
    }
}
