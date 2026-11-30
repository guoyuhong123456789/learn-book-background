package com.learn.javacode.core;

/**
 * 消息角色，对应 Python 版本中的 MessageRole = Literal["user", "assistant", "system", "tool"]。
 */
public enum MessageRole {

    USER("user"),
    ASSISTANT("assistant"),
    SYSTEM("system"),
    TOOL("tool");

    private final String value;

    MessageRole(String value) {
        this.value = value;
    }

    /**
     * 返回 OpenAI API 使用的角色名称。
     */
    public String value() {
        return value;
    }

    /**
     * 根据字符串解析角色，忽略大小写和首尾空白。
     *
     * @throws IllegalArgumentException 角色为 null 或不受支持时抛出
     */
    public static MessageRole from(String value) {
        if (value != null) {
            String normalized = value.trim();
            for (MessageRole role : values()) {
                if (role.value.equalsIgnoreCase(normalized)) {
                    return role;
                }
            }
        }
        throw new IllegalArgumentException("不支持的消息角色: " + value);
    }

    @Override
    public String toString() {
        return value;
    }
}
