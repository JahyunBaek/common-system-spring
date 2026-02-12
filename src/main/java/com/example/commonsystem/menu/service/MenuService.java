package com.example.commonsystem.menu.service;

import com.example.commonsystem.auth.security.AuthUser;
import com.example.commonsystem.global.error.AppException;
import com.example.commonsystem.global.error.ErrorCode;
import com.example.commonsystem.menu.dto.MenuNode;
import com.example.commonsystem.menu.mapper.MenuMapper;
import com.example.commonsystem.menu.model.MenuRecord;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class MenuService {

    private final MenuMapper menuMapper;

    public MenuService(MenuMapper menuMapper) {
        this.menuMapper = menuMapper;
    }

    public List<MenuNode> getMenusForUser(AuthUser user) {
        List<MenuRecord> all = menuMapper.selectAll().stream()
                .filter(MenuRecord::isUseYn)
                .filter(m -> {
                    if (m.isAdminMenu()) {
                        return "ADMIN".equalsIgnoreCase(user.roleCode());
                    }
                    return true;
                })
                .toList();

        return buildTree(all);
    }

    public List<MenuNode> getAllMenusTree() {
        return buildTree(menuMapper.selectAll());
    }

    @Transactional
    public MenuRecord create(MenuRecord r) {
        menuMapper.insert(r);
        return r;
    }

    @Transactional
    public void update(MenuRecord r) {
        int updated = menuMapper.update(r);
        if (updated != 1) {
            throw new AppException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "메뉴를 찾을 수 없습니다.");
        }
    }

    @Transactional
    public void delete(long menuId) {
        int deleted = menuMapper.delete(menuId);
        if (deleted != 1) {
            throw new AppException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "메뉴를 찾을 수 없습니다.");
        }
    }

    @Transactional
    public void reorder(List<ReorderItem> items) {
        for (ReorderItem it : items) {
            menuMapper.updateParentAndSort(it.menuId(), it.parentMenuId(), it.sortOrder());
        }
    }

    public record ReorderItem(long menuId, Long parentMenuId, int sortOrder) {}

    private List<MenuNode> buildTree(List<MenuRecord> list) {
        Map<Long, MenuNode> map = new LinkedHashMap<>();
        for (MenuRecord r : list) {
            MenuNode n = new MenuNode();
            n.setMenuId(r.getMenuId());
            n.setParentMenuId(r.getParentMenuId());
            n.setMenuName(r.getMenuName());
            n.setPath(r.getPath());
            n.setIcon(r.getIcon());
            n.setSortOrder(r.getSortOrder());
            n.setUseYn(r.isUseYn());
            n.setAdminMenu(r.isAdminMenu());
            map.put(n.getMenuId(), n);
        }

        List<MenuNode> roots = new ArrayList<>();
        for (MenuNode n : map.values()) {
            Long pid = n.getParentMenuId();
            if (pid == null) {
                roots.add(n);
            } else {
                MenuNode parent = map.get(pid);
                if (parent != null) {
                    parent.getChildren().add(n);
                } else {
                    roots.add(n);
                }
            }
        }

        sortRecursive(roots);
        return roots.stream()
                .sorted(Comparator.comparingInt(MenuNode::getSortOrder).thenComparingLong(MenuNode::getMenuId))
                .collect(Collectors.toList());
    }

    private void sortRecursive(List<MenuNode> nodes) {
        for (MenuNode n : nodes) {
            n.getChildren().sort(Comparator.comparingInt(MenuNode::getSortOrder).thenComparingLong(MenuNode::getMenuId));
            sortRecursive(n.getChildren());
        }
    }
}
