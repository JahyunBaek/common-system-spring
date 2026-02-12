package com.example.commonsystem.global.audit;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface AuditMapper {
    int insert(@Param("actorUserId") Long actorUserId,
               @Param("action") String action,
               @Param("targetType") String targetType,
               @Param("targetId") String targetId,
               @Param("beforeJson") String beforeJson,
               @Param("afterJson") String afterJson,
               @Param("ip") String ip,
               @Param("userAgent") String userAgent);
}
