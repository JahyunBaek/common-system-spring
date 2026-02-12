package com.example.commonsystem.bbs.mapper;

import com.example.commonsystem.bbs.dto.PostDetail;
import com.example.commonsystem.bbs.dto.PostListItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

@Mapper
public interface PostMapper {
    long countByBoard(@Param("boardId") long boardId);
    List<PostListItem> selectByBoardPaged(@Param("boardId") long boardId,
                                         @Param("limit") int limit,
                                         @Param("offset") int offset);

    int insert(@Param("boardId") long boardId,
               @Param("title") String title,
               @Param("content") String content,
               @Param("notice") boolean notice,
               @Param("createdBy") long createdBy);

    Optional<PostDetail> selectDetail(@Param("postId") long postId);
    int incrementView(@Param("postId") long postId);

    Optional<Long> selectOwner(@Param("postId") long postId);

    int update(@Param("postId") long postId,
               @Param("title") String title,
               @Param("content") String content,
               @Param("notice") boolean notice,
               @Param("updatedBy") long updatedBy);

    int softDelete(@Param("postId") long postId,
                   @Param("updatedBy") long updatedBy);
}
