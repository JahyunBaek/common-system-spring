package com.example.commonsystem.bbs.service;

import com.example.commonsystem.auth.security.AuthUser;
import com.example.commonsystem.bbs.dto.*;
import com.example.commonsystem.bbs.mapper.BoardMapper;
import com.example.commonsystem.bbs.mapper.CommentMapper;
import com.example.commonsystem.bbs.mapper.PostMapper;
import com.example.commonsystem.bbs.model.BoardRecord;
import com.example.commonsystem.global.error.AppException;
import com.example.commonsystem.global.error.ErrorCode;
import com.example.commonsystem.global.security.SecurityUtils;
import com.example.commonsystem.menu.mapper.MenuMapper;
import com.example.commonsystem.menu.model.MenuRecord;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BbsService {

    private final BoardMapper boardMapper;
    private final PostMapper postMapper;
    private final CommentMapper commentMapper;
    private final MenuMapper menuMapper;

    public BbsService(BoardMapper boardMapper, PostMapper postMapper, CommentMapper commentMapper, MenuMapper menuMapper) {
        this.boardMapper = boardMapper;
        this.postMapper = postMapper;
        this.commentMapper = commentMapper;
        this.menuMapper = menuMapper;
    }

    // -------- Admin boards --------
    public List<BoardRecord> boards() {
        return boardMapper.selectAll();
    }

    @Transactional
    public BoardRecord createBoard(BoardCreateRequest req) {
        if (req.boardCode() == null || req.boardCode().isBlank()) {
            throw new AppException(HttpStatus.BAD_REQUEST, ErrorCode.VALIDATION_ERROR, "boardCode는 필수입니다.");
        }
        if (boardMapper.selectByCode(req.boardCode()).isPresent()) {
            throw new AppException(HttpStatus.CONFLICT, ErrorCode.CONFLICT, "이미 존재하는 boardCode 입니다.");
        }

        BoardRecord b = new BoardRecord(0L, req.boardCode(), req.boardName(), req.description(), null, req.useYn());
        boardMapper.insert(b);

        if (req.createMenu()) {
            String path = "/board/" + b.getBoardId();

            MenuRecord menu = new MenuRecord(
                    0L,
                    req.menuParentId(),
                    (req.menuName() != null && !req.menuName().isBlank()) ? req.menuName() : req.boardName(),
                    path,
                    req.icon(),
                    req.menuSortOrder(),
                    true,
                    false
            );
            menuMapper.insert(menu);

            boardMapper.updateMenuId(b.getBoardId(), menu.getMenuId());
            b.setMenuId(menu.getMenuId());
        }

        return b;
    }

    @Transactional
    public void updateBoard(long boardId, BoardUpdateRequest req) {
        BoardRecord current = boardMapper.selectById(boardId)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "게시판을 찾을 수 없습니다."));

        BoardRecord updated = new BoardRecord(
                current.getBoardId(),
                current.getBoardCode(),
                req.boardName(),
                req.description(),
                current.getMenuId(),
                req.useYn()
        );
        boardMapper.update(updated);
    }

    @Transactional
    public void deleteBoard(long boardId) {
        BoardRecord current = boardMapper.selectById(boardId)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "게시판을 찾을 수 없습니다."));

        long postCount = boardMapper.countPosts(boardId);
        if (postCount > 0) {
            // safer behavior: if posts exist, just disable
            BoardRecord disabled = new BoardRecord(current.getBoardId(), current.getBoardCode(), current.getBoardName(), current.getDescription(), current.getMenuId(), false);
            boardMapper.update(disabled);
            return;
        }

        boardMapper.delete(boardId);
    }

    // -------- Posts --------
    public PageResponse<PostListItem> listPosts(long boardId, int page, int size) {
        int safeSize = Math.max(1, Math.min(size, 50));
        int safePage = Math.max(1, page);
        int offset = (safePage - 1) * safeSize;

        long total = postMapper.countByBoard(boardId);
        List<PostListItem> items = postMapper.selectByBoardPaged(boardId, safeSize, offset);
        int totalPages = (int) Math.ceil(total / (double) safeSize);

        return new PageResponse<>(items, safePage, safeSize, total, totalPages);
    }

    @Transactional
    public long createPost(long boardId, PostCreateRequest req) {
        AuthUser u = SecurityUtils.requireUser();
        boardMapper.selectById(boardId)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "게시판을 찾을 수 없습니다."));

        postMapper.insert(boardId, req.title(), req.content(), req.notice(), u.userId());
        return 0L;
    }

    @Transactional
    public PostDetail getPost(long postId, boolean incView) {
        if (incView) {
            postMapper.incrementView(postId);
        }
        return postMapper.selectDetail(postId)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "게시글을 찾을 수 없습니다."));
    }

    @Transactional
    public void updatePost(long postId, PostUpdateRequest req) {
        AuthUser u = SecurityUtils.requireUser();
        Long owner = postMapper.selectOwner(postId).orElse(null);

        if (!SecurityUtils.isAdmin(u) && (owner == null || owner != u.userId())) {
            throw new AppException(HttpStatus.FORBIDDEN, ErrorCode.FORBIDDEN, "수정 권한이 없습니다.");
        }

        int updated = postMapper.update(postId, req.title(), req.content(), req.notice(), u.userId());
        if (updated != 1) {
            throw new AppException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "게시글을 찾을 수 없습니다.");
        }
    }

    @Transactional
    public void deletePost(long postId) {
        AuthUser u = SecurityUtils.requireUser();
        Long owner = postMapper.selectOwner(postId).orElse(null);

        if (!SecurityUtils.isAdmin(u) && (owner == null || owner != u.userId())) {
            throw new AppException(HttpStatus.FORBIDDEN, ErrorCode.FORBIDDEN, "삭제 권한이 없습니다.");
        }

        int updated = postMapper.softDelete(postId, u.userId());
        if (updated != 1) {
            throw new AppException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "게시글을 찾을 수 없습니다.");
        }
    }

    // -------- Comments --------
    public List<CommentItem> listComments(long postId) {
        return commentMapper.selectByPost(postId);
    }

    @Transactional
    public void createComment(long postId, CommentCreateRequest req) {
        AuthUser u = SecurityUtils.requireUser();
        postMapper.selectOwner(postId)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "게시글을 찾을 수 없습니다."));

        commentMapper.insert(postId, req.parentCommentId(), req.content(), u.userId());
    }

    @Transactional
    public void updateComment(long commentId, CommentUpdateRequest req) {
        AuthUser u = SecurityUtils.requireUser();
        Long owner = commentMapper.selectOwner(commentId).orElse(null);

        if (!SecurityUtils.isAdmin(u) && (owner == null || owner != u.userId())) {
            throw new AppException(HttpStatus.FORBIDDEN, ErrorCode.FORBIDDEN, "수정 권한이 없습니다.");
        }

        int updated = commentMapper.update(commentId, req.content(), u.userId());
        if (updated != 1) {
            throw new AppException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "댓글을 찾을 수 없습니다.");
        }
    }

    @Transactional
    public void deleteComment(long commentId) {
        AuthUser u = SecurityUtils.requireUser();
        Long owner = commentMapper.selectOwner(commentId).orElse(null);

        if (!SecurityUtils.isAdmin(u) && (owner == null || owner != u.userId())) {
            throw new AppException(HttpStatus.FORBIDDEN, ErrorCode.FORBIDDEN, "삭제 권한이 없습니다.");
        }

        int updated = commentMapper.softDelete(commentId, u.userId());
        if (updated != 1) {
            throw new AppException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "댓글을 찾을 수 없습니다.");
        }
    }
}
