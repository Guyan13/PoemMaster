package com.poemaster.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Redis 缓存工具类。
 * 封装字符串缓存与 JSON 对象缓存的读写操作，统一 TTL 管理。
 *
 * <p>缓存键命名规范（与 Architecture.md 对齐）：
 * <ul>
 *   <li>guess:question:{questionId} — 看图猜诗题目映射</li>
 *   <li>level:exam:{examId}:questions — 考试题目列表</li>
 *   <li>level:exam:{examId}:user — 考试关联用户</li>
 *   <li>user:{userId} — 用户信息</li>
 *   <li>ranking:{type} — 排行榜</li>
 * </ul>
 */
@Component
@RequiredArgsConstructor
public class RedisCacheHelper {

    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;

    // ================== 字符串操作 ==================

    public void set(String key, String value, long timeout, TimeUnit unit) {
        stringRedisTemplate.opsForValue().set(key, value, timeout, unit);
    }

    public String get(String key) {
        return stringRedisTemplate.opsForValue().get(key);
    }

    public Boolean delete(String key) {
        return stringRedisTemplate.delete(key);
    }

    public Boolean hasKey(String key) {
        return stringRedisTemplate.hasKey(key);
    }

    public Long increment(String key, long delta) {
        return stringRedisTemplate.opsForValue().increment(key, delta);
    }

    // ================== JSON 对象操作 ==================

    /**
     * 将对象序列化为 JSON 存入 Redis。
     */
    @SneakyThrows
    public void setObject(String key, Object value, long timeout, TimeUnit unit) {
        String json = objectMapper.writeValueAsString(value);
        stringRedisTemplate.opsForValue().set(key, json, timeout, unit);
    }

    /**
     * 从 Redis 读取 JSON 并反序列化为指定类型对象。
     */
    @SneakyThrows
    public <T> T getObject(String key, Class<T> clazz) {
        String json = stringRedisTemplate.opsForValue().get(key);
        if (json == null) {
            return null;
        }
        return objectMapper.readValue(json, clazz);
    }

    /**
     * 从 Redis 读取 JSON 并反序列化为带泛型的对象（如 List&lt;Long&gt;）。
     */
    @SneakyThrows
    public <T> T getObject(String key, TypeReference<T> typeReference) {
        String json = stringRedisTemplate.opsForValue().get(key);
        if (json == null) {
            return null;
        }
        return objectMapper.readValue(json, typeReference);
    }

    /**
     * 将 List 序列化为 JSON 存入 Redis。
     */
    @SneakyThrows
    public <T> void setList(String key, List<T> value, long timeout, TimeUnit unit) {
        String json = objectMapper.writeValueAsString(value);
        stringRedisTemplate.opsForValue().set(key, json, timeout, unit);
    }

    /**
     * 从 Redis 读取 JSON 并反序列化为 List。
     */
    @SneakyThrows
    public <T> List<T> getList(String key, Class<T> elementClass) {
        String json = stringRedisTemplate.opsForValue().get(key);
        if (json == null) {
            return null;
        }
        JavaType type = objectMapper.getTypeFactory().constructCollectionType(List.class, elementClass);
        return objectMapper.readValue(json, type);
    }
}
