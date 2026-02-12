package com.example.commonsystem.bbs.controller;

import com.example.commonsystem.bbs.dto.BoardCreateRequest;
import com.example.commonsystem.bbs.dto.BoardUpdateRequest;
import com.example.commonsystem.bbs.model.BoardRecord;
import com.example.commonsystem.bbs.service.BbsService;
import com.example.commonsystem.global.dto.ApiResponse;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/boards")
public class AdminBoardController {

    private final BbsService service;

    public AdminBoardController(BbsService service) {
        this.service = service;
    }

    @GetMapping
    public ApiResponse<List<BoardRecord>> boards() {
        return ApiResponse.ok(service.boards());
    }

    @PostMapping
    public ApiResponse<BoardRecord> create(@RequestBody BoardCreateRequest req) {
        return ApiResponse.ok(service.createBoard(req));
    }

    @PutMapping("/{boardId}")
    public ApiResponse<Void> update(@PathVariable("boardId") long boardId, @RequestBody BoardUpdateRequest req) {
        service.updateBoard(boardId, req);
        return ApiResponse.ok();
    }

    @DeleteMapping("/{boardId}")
    public ApiResponse<Void> delete(@PathVariable("boardId") long boardId) {
        service.deleteBoard(boardId);
        return ApiResponse.ok();
    }
}
