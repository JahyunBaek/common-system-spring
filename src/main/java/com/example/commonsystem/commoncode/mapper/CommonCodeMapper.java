package com.example.commonsystem.commoncode.mapper;

import com.example.commonsystem.commoncode.model.CodeGroupRecord;
import com.example.commonsystem.commoncode.model.CodeRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

@Mapper
public interface CommonCodeMapper {

    // groups
    List<CodeGroupRecord> selectGroups();
    Optional<CodeGroupRecord> selectGroup(@Param("groupCode") String groupCode);
    int insertGroup(CodeGroupRecord g);
    int updateGroup(CodeGroupRecord g);
    int deleteGroup(@Param("groupCode") String groupCode);

    // codes
    List<CodeRecord> selectCodesByGroup(@Param("groupCode") String groupCode);
    int insertCode(CodeRecord c);
    int updateCode(CodeRecord c);
    int deleteCode(@Param("groupCode") String groupCode, @Param("code") String code);
    int deleteCodesByGroup(@Param("groupCode") String groupCode);
}
