package com.example.commonsystem.bbs.controller;

import com.example.commonsystem.bbs.dto.*;
import com.example.commonsystem.bbs.service.BbsService;
import com.example.commonsystem.global.dto.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class BbsController {

    private final BbsService service;

    public BbsController(BbsService service) {
        this.service = service;
    }

    // Posts
    @GetMapping("/boards/{boardId}/posts")
    public ApiResponse<PageResponse<PostListItem>> listPosts(@PathVariable long boardId,
                                                            @RequestParam( defaultValue = "1") int page,
                                                            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(service.listPosts(boardId, page, size));
    }

    @PostMapping("/boards/{boardId}/posts")
    public ApiResponse<Long> createPost(@PathVariable("boardId") long boardId, @Valid @RequestBody PostCreateRequest req) {
        return ApiResponse.ok(service.createPost(boardId, req));
    }

    @GetMapping("/posts/{postId}")
    public ApiResponse<PostDetail> post(@PathVariable("postId") long postId,
                                       @RequestParam(defaultValue = "true") boolean incView) {
        return ApiResponse.ok(service.getPost(postId, incView));
    }

    @PutMapping("/posts/{postId}")
    public ApiResponse<Void> updatePost(@PathVariable("postId") long postId, @Valid @RequestBody PostUpdateRequest req) {
        service.updatePost(postId, req);
        return ApiResponse.ok();
    }

    @DeleteMapping("/posts/{postId}")
    public ApiResponse<Void> deletePost(@PathVariable("postId") long postId) {
        service.deletePost(postId);
        return ApiResponse.ok();
    }

    // Comments
    @GetMapping("/posts/{postId}/comments")
    public ApiResponse<List<CommentItem>> comments(@PathVariable("postId") long postId) {
        return ApiResponse.ok(service.listComments(postId));
    }

    @PostMapping("/posts/{postId}/comments")
    public ApiResponse<Void> createComment(@PathVariable("postId") long postId, @Valid @RequestBody CommentCreateRequest req) {
        service.createComment(postId, req);
        return ApiResponse.ok();
    }

    @PutMapping("/comments/{commentId}")
    public ApiResponse<Void> updateComment(@PathVariable("commentId") long commentId, @Valid @RequestBody CommentUpdateRequest req) {
        service.updateComment(commentId, req);
        return ApiResponse.ok();
    }

    @DeleteMapping("/comments/{commentId}")
    public ApiResponse<Void> deleteComment(@PathVariable("commentId") long commentId) {
        service.deleteComment(commentId);
        return ApiResponse.ok();
    }
}
