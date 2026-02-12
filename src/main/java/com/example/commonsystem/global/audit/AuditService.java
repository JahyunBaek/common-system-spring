package com.example.commonsystem.global.audit;

import com.example.commonsystem.auth.security.AuthUser;
import com.example.commonsystem.global.security.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;

@Service
public class AuditService {

    private final AuditMapper mapper;

    public AuditService(AuditMapper mapper) {
        this.mapper = mapper;
    }

    public void log(HttpServletRequest req, String action, String targetType, String targetId, String beforeJson, String afterJson) {
        AuthUser u = SecurityUtils.currentUserOrNull();
        Long actorId = u == null ? null : u.userId();
        String ua = req.getHeader("User-Agent");
        String ip = req.getRemoteAddr();
        mapper.insert(actorId, action, targetType, targetId, beforeJson, afterJson, ip, ua);
    }
}
