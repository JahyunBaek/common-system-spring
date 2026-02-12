package com.example.commonsystem.commoncode.cache;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.commonsystem.commoncode.model.CodeRecord;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class CommonCodeCache {

    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;

    public CommonCodeCache(StringRedisTemplate redis, ObjectMapper objectMapper) {
        this.redis = redis;
        this.objectMapper = objectMapper;
    }

    private String key(String groupCode) {
        return "cmn:code:" + groupCode;
    }

    public List<CodeRecord> getAll(String groupCode) {
        Map<Object, Object> map = redis.opsForHash().entries(key(groupCode));
        if (map == null || map.isEmpty()) return List.of();

        List<CodeRecord> list = new ArrayList<>();
        for (Object v : map.values()) {
            try {
                list.add(objectMapper.readValue(String.valueOf(v), CodeRecord.class));
            } catch (Exception ignored) {}
        }

        return list.stream()
                .sorted(Comparator.comparingInt(CodeRecord::sortOrder).thenComparing(CodeRecord::code))
                .collect(Collectors.toList());
    }

    public void putAll(String groupCode, List<CodeRecord> codes) {
        String k = key(groupCode);
        redis.delete(k);

        if (codes == null || codes.isEmpty()) return;

        Map<String, String> payload = new HashMap<>();
        for (CodeRecord c : codes) {
            try {
                payload.put(c.code(), objectMapper.writeValueAsString(c));
            } catch (Exception ignored) {}
        }
        redis.opsForHash().putAll(k, payload);
    }

    public void evict(String groupCode) {
        redis.delete(key(groupCode));
    }
}
