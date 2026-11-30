package com.learn.javacode.core;

import com.learn.javacode.core.tool.ToolCall;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * MySimpleAgent 的单元测试，重点覆盖工具调用文本的解析。
 */
class MySimpleAgentTest {

    @Test
    void parsesMultipleToolCalls() {
        List<ToolCall> calls = newAgent().parse_tool_calls(
                "先查一下 [TOOL_CALL:search: java 教程 ] 再算一下 [TOOL_CALL:calc:1+1]");

        assertEquals(2, calls.size());
        assertEquals(new ToolCall("search", "java 教程", "[TOOL_CALL:search: java 教程 ]"), calls.get(0));
        assertEquals(new ToolCall("calc", "1+1", "[TOOL_CALL:calc:1+1]"), calls.get(1));
    }

    @Test
    void returnsEmptyWhenNoToolCall() {
        MySimpleAgent agent = newAgent();

        assertTrue(agent.parse_tool_calls("普通回复，没有工具调用").isEmpty());
        assertTrue(agent.parse_tool_calls("").isEmpty());
        assertTrue(agent.parse_tool_calls(null).isEmpty());
    }

    @Test
    void ignoresMalformedToolCall() {
        MySimpleAgent agent = newAgent();

        assertTrue(agent.parse_tool_calls("[TOOL_CALL:只有工具名]").isEmpty());
        assertTrue(agent.parse_tool_calls("[TOOL_CALL:name:params").isEmpty());
    }

    private MySimpleAgent newAgent() {
        HelloAgentsLLM llm = new HelloAgentsLLM("test-model", "sk-test", "http://127.0.0.1:1/v1", 5);
        return new MySimpleAgent("test-agent", llm, "You are helpful.", null, Map.of(), true);
    }
}
