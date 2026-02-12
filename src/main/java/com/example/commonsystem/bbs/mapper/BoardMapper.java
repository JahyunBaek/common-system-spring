package com.example.commonsystem.bbs.mapper;

import com.example.commonsystem.bbs.model.BoardRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

@Mapper
public interface BoardMapper {
    List<BoardRecord> selectAll();
    Optional<BoardRecord> selectById(@Param("boardId") long boardId);
    Optional<BoardRecord> selectByCode(@Param("boardCode") String boardCode);

    int insert(BoardRecord record);
    int update(BoardRecord record);
    int delete(@Param("boardId") long boardId);

    int updateMenuId(@Param("boardId") long boardId, @Param("menuId") Long menuId);

    long countPosts(@Param("boardId") long boardId);
}
