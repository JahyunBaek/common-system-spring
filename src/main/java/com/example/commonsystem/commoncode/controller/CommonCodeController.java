package com.example.commonsystem.commoncode.controller;

import com.example.commonsystem.commoncode.dto.CodeItem;
import com.example.commonsystem.commoncode.service.CommonCodeService;
import com.example.commonsystem.global.dto.ApiResponse;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/common-codes")
public class CommonCodeController {

    private final CommonCodeService service;

    public CommonCodeController(CommonCodeService service) {
        this.service = service;
    }

    @GetMapping("/{groupCode}")
    public ApiResponse<List<CodeItem>> activeCodes(@PathVariable String groupCode) {
        return ApiResponse.ok(service.getActiveCodes(groupCode));
    }
}
