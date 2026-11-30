package com.learn.javacode.core.tool;

import java.util.Objects;

/**
 * 一个待执行的工具任务，对应 Python 版并行任务列表中的
 * {@code {"tool_name": ..., "input_data": ...}}。
 */
public class ToolTask {

    private final String toolName;

    private final String inputData;

    public ToolTask(String toolName, String inputData) {
        this.toolName = toolName;
        this.inputData = inputData;
    }

    public String getToolName() {
        return toolName;
    }

    public String getInputData() {
        return inputData;
    }

    @Override
    public String toString() {
        return "ToolTask(toolName=" + toolName + ", inputData=" + inputData + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ToolTask)) {
            return false;
        }
        ToolTask other = (ToolTask) o;
        return Objects.equals(toolName, other.toolName)
                && Objects.equals(inputData, other.inputData);
    }

    @Override
    public int hashCode() {
        return Objects.hash(toolName, inputData);
    }
}
