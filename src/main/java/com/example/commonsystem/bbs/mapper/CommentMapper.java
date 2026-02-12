package com.example.commonsystem.bbs.mapper;

import com.example.commonsystem.bbs.dto.CommentItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

@Mapper
public interface CommentMapper {
    List<CommentItem> selectByPost(@Param("postId") long postId);

    int insert(@Param("postId") long postId,
               @Param("parentCommentId") Long parentCommentId,
               @Param("content") String content,
               @Param("createdBy") long createdBy);

    Optional<Long> selectOwner(@Param("commentId") long commentId);

    int update(@Param("commentId") long commentId,
               @Param("content") String content,
               @Param("updatedBy") long updatedBy);

    int softDelete(@Param("commentId") long commentId,
                   @Param("updatedBy") long updatedBy);
}
