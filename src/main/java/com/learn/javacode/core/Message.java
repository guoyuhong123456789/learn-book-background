package com.learn.javacode.core;

import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 消息类，对应 Python 版本中的 Message。
 * 一条消息由内容、角色、时间戳和可选的元数据组成。
 */
public class Message {

    private final String content;

    private final MessageRole role;

    private final Instant timestamp;

    private final Map<String, Object> metadata;

    /**
     * 校验参数并补全默认值：时间戳默认当前时间，元数据默认空 Map。
     */
    public Message(String content, MessageRole role, Instant timestamp, Map<String, Object> metadata) {
        if (content == null) {
            throw new IllegalArgumentException("消息内容不能为空。");
        }
        if (role == null) {
            throw new IllegalArgumentException("消息角色不能为空。");
        }
        this.content = content;
        this.role = role;
        this.timestamp = timestamp == null ? Instant.now() : timestamp;
        this.metadata = metadata == null || metadata.isEmpty()
                ? Map.of()
                : Collections.unmodifiableMap(new LinkedHashMap<>(metadata));
    }

    /**
     * 使用当前时间创建一条消息。
     */
    public Message(String content, MessageRole role) {
        this(content, role, null, null);
    }

    /**
     * 使用角色名称（user、assistant、system、tool）创建一条消息。
     */
    public Message(String content, String role) {
        this(content, MessageRole.from(role), null, null);
    }

    public String getContent() {
        return content;
    }

    public MessageRole getRole() {
        return role;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }

    /**
     * 转换为 OpenAI API 格式的字典：{"role": ..., "content": ...}。
     */
    public Map<String, String> toMap() {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("role", role.value());
        map.put("content", content);
        return Collections.unmodifiableMap(map);
    }

    @Override
    public String toString() {
        return "[" + role.value() + "] " + content;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Message other)) {
            return false;
        }
        return content.equals(other.content)
                && role == other.role
                && timestamp.equals(other.timestamp)
                && metadata.equals(other.metadata);
    }

    @Override
    public int hashCode() {
        return Objects.hash(content, role, timestamp, metadata);
    }
}
