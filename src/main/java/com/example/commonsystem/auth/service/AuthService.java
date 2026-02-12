package com.example.commonsystem.auth.service;

import com.example.commonsystem.auth.dto.*;
import com.example.commonsystem.auth.mapper.RefreshTokenMapper;
import com.example.commonsystem.auth.mapper.UserMapper;
import com.example.commonsystem.auth.model.UserRecord;
import com.example.commonsystem.auth.security.AuthUser;
import com.example.commonsystem.auth.security.CookieProperties;
import com.example.commonsystem.auth.security.JwtProperties;
import com.example.commonsystem.auth.security.JwtProvider;
import com.example.commonsystem.global.error.AppException;
import com.example.commonsystem.global.error.ErrorCode;
import com.example.commonsystem.global.security.SecurityUtils;
import com.example.commonsystem.menu.dto.MenuNode;
import com.example.commonsystem.menu.service.MenuService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService {

    private static final String REFRESH_COOKIE = "refreshToken";

    private final UserMapper userMapper;
    private final RefreshTokenMapper refreshTokenMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;
    private final JwtProperties jwtProps;
    private final CookieProperties cookieProps;
    private final MenuService menuService;

    public AuthService(UserMapper userMapper,
                       RefreshTokenMapper refreshTokenMapper,
                       PasswordEncoder passwordEncoder,
                       JwtProvider jwtProvider,
                       JwtProperties jwtProps,
                       CookieProperties cookieProps,
                       MenuService menuService) {
        this.userMapper = userMapper;
        this.refreshTokenMapper = refreshTokenMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtProvider = jwtProvider;
        this.jwtProps = jwtProps;
        this.cookieProps = cookieProps;
        this.menuService = menuService;
    }

    @Transactional
    public LoginResponse login(LoginRequest req, HttpServletRequest httpReq, HttpServletResponse httpRes) {
        UserRecord user = userMapper.selectByUsername(req.username())
                .orElseThrow(() -> new AppException(HttpStatus.UNAUTHORIZED, ErrorCode.UNAUTHORIZED, "아이디 또는 비밀번호가 올바르지 않습니다."));

        if (!user.useYn()) {
            throw new AppException(HttpStatus.FORBIDDEN, ErrorCode.FORBIDDEN, "비활성화된 사용자입니다.");
        }
        if (!passwordEncoder.matches(req.password(), user.passwordHash())) {
            throw new AppException(HttpStatus.UNAUTHORIZED, ErrorCode.UNAUTHORIZED, "아이디 또는 비밀번호가 올바르지 않습니다.");
        }

        AuthUser principal = new AuthUser(user.userId(), user.username(), user.roleCode(), user.displayName());
        String access = jwtProvider.createAccessToken(principal);
        Instant accessExp = Instant.now().plus(jwtProps.accessMinutes(), ChronoUnit.MINUTES);

        String refreshToken = newRefreshToken();
        String refreshHash = sha256Hex(refreshToken);
        Instant refreshExp = Instant.now().plus(jwtProps.refreshMinutes(), ChronoUnit.MINUTES);

        refreshTokenMapper.insertToken(
                user.userId(),
                refreshHash,
                refreshExp,
                httpReq.getHeader("User-Agent"),
                ipOrNull(httpReq)
        );

        userMapper.updateLastLoginAt(user.userId());

        setRefreshCookie(httpRes, refreshToken, jwtProps.refreshMinutes() * 60);

        return new LoginResponse(access, accessExp, new UserSummary(user.userId(), user.username(), user.displayName(), user.roleCode()));
    }

    @Transactional
    public RefreshResponse refresh(HttpServletRequest httpReq, HttpServletResponse httpRes) {
        String refreshToken = readCookie(httpReq, REFRESH_COOKIE)
                .orElseThrow(() -> new AppException(HttpStatus.UNAUTHORIZED, ErrorCode.UNAUTHORIZED, "리프레시 토큰이 없습니다."));

        String tokenHash = sha256Hex(refreshToken);

        var stored = refreshTokenMapper.selectValidByHash(tokenHash, Instant.now())
                .orElseThrow(() -> new AppException(HttpStatus.UNAUTHORIZED, ErrorCode.UNAUTHORIZED, "리프레시 토큰이 유효하지 않습니다."));

        // Rotate: revoke current and issue a NEW refresh token
        refreshTokenMapper.revokeToken(stored.tokenId(), Instant.now(), null);

        UserRecord user = userMapper.selectById(stored.userId())
                .orElseThrow(() -> new AppException(HttpStatus.UNAUTHORIZED, ErrorCode.UNAUTHORIZED, "사용자 정보를 찾을 수 없습니다."));

        AuthUser principal = new AuthUser(user.userId(), user.username(), user.roleCode(), user.displayName());
        String access = jwtProvider.createAccessToken(principal);
        Instant accessExp = Instant.now().plus(jwtProps.accessMinutes(), ChronoUnit.MINUTES);

        String newRefresh = newRefreshToken();
        String newHash = sha256Hex(newRefresh);
        Instant newRefreshExp = Instant.now().plus(jwtProps.refreshMinutes(), ChronoUnit.MINUTES);

        refreshTokenMapper.insertToken(user.userId(), newHash, newRefreshExp, httpReq.getHeader("User-Agent"), ipOrNull(httpReq));
        refreshTokenMapper.setReplacedBy(stored.tokenId(), newHash);

        setRefreshCookie(httpRes, newRefresh, jwtProps.refreshMinutes() * 60);

        return new RefreshResponse(access, accessExp);
    }

    @Transactional
    public void logout(HttpServletRequest httpReq, HttpServletResponse httpRes) {
        Optional<String> refreshOpt = readCookie(httpReq, REFRESH_COOKIE);
        refreshOpt.ifPresent(rt -> {
            String hash = sha256Hex(rt);
            refreshTokenMapper.revokeByHash(hash, Instant.now());
        });

        clearRefreshCookie(httpRes);
    }

    public MeResponse me() {
        AuthUser u = SecurityUtils.requireUser();
        List<MenuNode> menus = menuService.getMenusForUser(u);
        return new MeResponse(
                new UserSummary(u.userId(), u.username(), u.displayName(), u.roleCode()),
                menus
        );
    }

    private static String newRefreshToken() {
        return UUID.randomUUID() + "." + UUID.randomUUID();
    }

    private static String sha256Hex(String s) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(s.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private static String ipOrNull(HttpServletRequest req) {
        String xf = req.getHeader("X-Forwarded-For");
        if (xf != null && !xf.isBlank()) {
            return xf.split(",")[0].trim();
        }
        return req.getRemoteAddr();
    }

    private void setRefreshCookie(HttpServletResponse res, String value, long maxAgeSeconds) {
        ResponseCookie cookie = ResponseCookie.from(REFRESH_COOKIE, value)
                .httpOnly(true)
                .secure(cookieProps.secure())
                .sameSite(cookieProps.sameSite())
                .path("/api/auth")
                .maxAge(maxAgeSeconds)
                .build();
        res.addHeader("Set-Cookie", cookie.toString());
    }

    private void clearRefreshCookie(HttpServletResponse res) {
        ResponseCookie cookie = ResponseCookie.from(REFRESH_COOKIE, "")
                .httpOnly(true)
                .secure(cookieProps.secure())
                .sameSite(cookieProps.sameSite())
                .path("/api/auth")
                .maxAge(0)
                .build();
        res.addHeader("Set-Cookie", cookie.toString());
    }

    private static Optional<String> readCookie(HttpServletRequest req, String name) {
        Cookie[] cookies = req.getCookies();
        if (cookies == null) return Optional.empty();
        for (Cookie c : cookies) {
            if (name.equals(c.getName())) {
                return Optional.ofNullable(c.getValue());
            }
        }
        return Optional.empty();
    }
}
