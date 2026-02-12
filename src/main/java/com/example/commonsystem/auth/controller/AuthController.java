package com.example.commonsystem.auth.controller;

import com.example.commonsystem.auth.dto.*;
import com.example.commonsystem.auth.service.AuthService;
import com.example.commonsystem.global.dto.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest req,
                                           HttpServletRequest httpReq,
                                           HttpServletResponse httpRes) {
        return ApiResponse.ok(authService.login(req, httpReq, httpRes));
    }

    @PostMapping("/refresh")
    public ApiResponse<RefreshResponse> refresh(HttpServletRequest httpReq, HttpServletResponse httpRes) {
        return ApiResponse.ok(authService.refresh(httpReq, httpRes));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(HttpServletRequest httpReq, HttpServletResponse httpRes) {
        authService.logout(httpReq, httpRes);
        return ApiResponse.ok();
    }

    @GetMapping("/me")
    public ApiResponse<MeResponse> me() {
        return ApiResponse.ok(authService.me());
    }
}
