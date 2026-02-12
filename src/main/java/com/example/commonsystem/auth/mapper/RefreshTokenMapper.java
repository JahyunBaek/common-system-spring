package com.example.commonsystem.auth.mapper;

import com.example.commonsystem.auth.model.RefreshTokenRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.Instant;
import java.util.Optional;

@Mapper
public interface RefreshTokenMapper {
    int insertToken(@Param("userId") long userId,
                    @Param("tokenHash") String tokenHash,
                    @Param("expiresAt") Instant expiresAt,
                    @Param("userAgent") String userAgent,
                    @Param("ip") String ip);

    Optional<RefreshTokenRecord> selectValidByHash(@Param("tokenHash") String tokenHash,
                                                  @Param("now") Instant now);

    int revokeToken(@Param("tokenId") long tokenId,
                    @Param("revokedAt") Instant revokedAt,
                    @Param("replacedByTokenHash") String replacedByTokenHash);

    int setReplacedBy(@Param("tokenId") long tokenId,
                      @Param("replacedByTokenHash") String replacedByTokenHash);

    int revokeByHash(@Param("tokenHash") String tokenHash,
                     @Param("revokedAt") Instant revokedAt);
}
