package com.example.commonsystem.commoncode.controller;

import com.example.commonsystem.commoncode.model.CodeGroupRecord;
import com.example.commonsystem.commoncode.model.CodeRecord;
import com.example.commonsystem.commoncode.service.CommonCodeService;
import com.example.commonsystem.global.dto.ApiResponse;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/common-codes")
public class AdminCommonCodeController {

    private final CommonCodeService service;

    public AdminCommonCodeController(CommonCodeService service) {
        this.service = service;
    }

    // groups
    @GetMapping("/groups")
    public ApiResponse<List<CodeGroupRecord>> groups() {
        return ApiResponse.ok(service.groups());
    }

    @PostMapping("/groups")
    public ApiResponse<Void> createGroup(@RequestBody CodeGroupRecord g) {
        service.createGroup(g);
        return ApiResponse.ok();
    }

    @PutMapping("/groups/{groupCode}")
    public ApiResponse<Void> updateGroup(@PathVariable String groupCode, @RequestBody CodeGroupRecord g) {
        CodeGroupRecord fixed = new CodeGroupRecord(groupCode, g.groupName(), g.description(), g.useYn(), g.sortOrder());
        service.updateGroup(fixed);
        return ApiResponse.ok();
    }

    @DeleteMapping("/groups/{groupCode}")
    public ApiResponse<Void> deleteGroup(@PathVariable String groupCode) {
        service.deleteGroup(groupCode);
        return ApiResponse.ok();
    }

    // codes
    @GetMapping
    public ApiResponse<List<CodeRecord>> codes(@RequestParam String groupCode) {
        return ApiResponse.ok(service.codesByGroup(groupCode));
    }

    @PostMapping
    public ApiResponse<Void> createCode(@RequestBody CodeRecord c) {
        service.createCode(c);
        return ApiResponse.ok();
    }

    @PutMapping("/{groupCode}/{code}")
    public ApiResponse<Void> updateCode(@PathVariable String groupCode, @PathVariable String code, @RequestBody CodeRecord c) {
        CodeRecord fixed = new CodeRecord(groupCode, code, c.value(), c.useYn(), c.sortOrder(), c.description());
        service.updateCode(fixed);
        return ApiResponse.ok();
    }

    @DeleteMapping("/{groupCode}/{code}")
    public ApiResponse<Void> deleteCode(@PathVariable String groupCode, @PathVariable String code) {
        service.deleteCode(groupCode, code);
        return ApiResponse.ok();
    }

    @PostMapping("/reload/{groupCode}")
    public ApiResponse<Void> reload(@PathVariable String groupCode) {
        service.reloadGroupCache(groupCode);
        return ApiResponse.ok();
    }
}
