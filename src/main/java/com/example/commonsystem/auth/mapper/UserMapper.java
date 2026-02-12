package com.example.commonsystem.auth.mapper;

import com.example.commonsystem.auth.model.UserRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Optional;

@Mapper
public interface UserMapper {
    Optional<UserRecord> selectByUsername(@Param("username") String username);
    Optional<UserRecord> selectById(@Param("userId") long userId);
    int updateLastLoginAt(@Param("userId") long userId);
}
