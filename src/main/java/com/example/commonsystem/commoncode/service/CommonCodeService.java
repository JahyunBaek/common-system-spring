package com.example.commonsystem.commoncode.service;

import com.example.commonsystem.commoncode.cache.CommonCodeCache;
import com.example.commonsystem.commoncode.dto.CodeItem;
import com.example.commonsystem.commoncode.mapper.CommonCodeMapper;
import com.example.commonsystem.commoncode.model.CodeGroupRecord;
import com.example.commonsystem.commoncode.model.CodeRecord;
import com.example.commonsystem.global.error.AppException;
import com.example.commonsystem.global.error.ErrorCode;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CommonCodeService {

    private final CommonCodeMapper mapper;
    private final CommonCodeCache cache;

    public CommonCodeService(CommonCodeMapper mapper, CommonCodeCache cache) {
        this.mapper = mapper;
        this.cache = cache;
    }

    // Public: active codes only, read from redis first
    public List<CodeItem> getActiveCodes(String groupCode) {
        List<CodeRecord> cached = cache.getAll(groupCode);
        if (!cached.isEmpty()) {
            return cached.stream()
                    .filter(CodeRecord::useYn)
                    .map(c -> new CodeItem(c.code(), c.value()))
                    .toList();
        }

        // Cache miss -> load from DB and fill cache
        List<CodeRecord> db = mapper.selectCodesByGroup(groupCode);
        cache.putAll(groupCode, db);

        return db.stream()
                .filter(CodeRecord::useYn)
                .map(c -> new CodeItem(c.code(), c.value()))
                .toList();
    }

    // Admin
    public List<CodeGroupRecord> groups() {
        return mapper.selectGroups();
    }

    public List<CodeRecord> codesByGroup(String groupCode) {
        return mapper.selectCodesByGroup(groupCode);
    }

    @Transactional
    public void createGroup(CodeGroupRecord g) {
        mapper.insertGroup(g);
    }

    @Transactional
    public void updateGroup(CodeGroupRecord g) {
        int updated = mapper.updateGroup(g);
        if (updated != 1) {
            throw new AppException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "그룹을 찾을 수 없습니다.");
        }
    }

    @Transactional
    public void deleteGroup(String groupCode) {
        mapper.deleteGroup(groupCode);
        cache.evict(groupCode);
    }

    @Transactional
    public void createCode(CodeRecord c) {
        mapper.insertCode(c);
        reloadGroupCache(c.groupCode());
    }

    @Transactional
    public void updateCode(CodeRecord c) {
        int updated = mapper.updateCode(c);
        if (updated != 1) {
            throw new AppException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "코드를 찾을 수 없습니다.");
        }
        reloadGroupCache(c.groupCode());
    }

    @Transactional
    public void deleteCode(String groupCode, String code) {
        mapper.deleteCode(groupCode, code);
        reloadGroupCache(groupCode);
    }

    @Transactional
    public void reloadGroupCache(String groupCode) {
        List<CodeRecord> db = mapper.selectCodesByGroup(groupCode);
        cache.putAll(groupCode, db);
    }
}
