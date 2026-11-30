package com.learn.javacode.core.tool;

import java.util.Objects;

/**
 * 一次工具调用，对应 Python 版 parse_tool_calls 返回的 dict：
 * {@code {'tool_name': ..., 'parameters': ..., 'original': ...}}。
 */
public class ToolCall {

    private final String toolName;

    private final String parameters;

    private final String original;

    public ToolCall(String toolName, String parameters, String original) {
        this.toolName = toolName;
        this.parameters = parameters;
        this.original = original;
    }

    /**
     * 工具名，已去掉首尾空白。
     */
    public String getToolName() {
        return toolName;
    }

    /**
     * 参数，已去掉首尾空白。
     */
    public String getParameters() {
        return parameters;
    }

    /**
     * 原始文本片段，形如 {@code [TOOL_CALL:工具名:参数]}。
     */
    public String getOriginal() {
        return original;
    }

    @Override
    public String toString() {
        return "ToolCall(toolName=" + toolName + ", parameters=" + parameters + ", original=" + original + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ToolCall other)) {
            return false;
        }
        return Objects.equals(toolName, other.toolName)
                && Objects.equals(parameters, other.parameters)
                && Objects.equals(original, other.original);
    }

    @Override
    public int hashCode() {
        return Objects.hash(toolName, parameters, original);
    }
}
