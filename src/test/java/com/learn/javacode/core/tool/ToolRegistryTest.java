package com.learn.javacode.core.tool;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * ToolRegistry 的单元测试，重点覆盖工具描述文本与 OpenAI schema 的生成。
 */
class ToolRegistryTest {

    @Test
    void returnsEmptyWhenNoToolRegistered() {
        ToolRegistry registry = new ToolRegistry();

        assertEquals("", registry.getToolsDescription());
        assertTrue(registry.to_openai_schema().isEmpty());
    }

    @Test
    void formatsToolsInRegistrationOrder() {
        ToolRegistry registry = new ToolRegistry();
        registry.register_tool(new StubTool("search", "搜索互联网",
                List.of(new ToolParameter("query", "搜索关键词", "string", true))));
        registry.register_tool(new StubTool("calc", "计算表达式", List.of()));

        assertEquals("""
                - search: 搜索互联网
                  参数: query(string，必需): 搜索关键词
                - calc: 计算表达式""", registry.getToolsDescription());
    }

    @Test
    void convertsToolsToOpenAiSchema() {
        ToolRegistry registry = new ToolRegistry();
        registry.register_tool(new StubTool("search", "搜索互联网", List.of(
                new ToolParameter("query", "搜索关键词", "string", true),
                new ToolParameter("limit", "返回条数", "integer", false))));
        registry.register_tool(new StubTool("calc", "计算表达式", List.of()));

        JSONArray schemas = registry.to_openai_schema();

        assertEquals(2, schemas.size());

        JSONObject search = schemas.getJSONObject(0);
        assertEquals("function", search.get("type"));
        JSONObject searchFunction = search.getJSONObject("function");
        assertEquals("search", searchFunction.get("name"));
        assertEquals("搜索互联网", searchFunction.get("description"));

        JSONObject parameters = searchFunction.getJSONObject("parameters");
        assertEquals("object", parameters.get("type"));
        JSONArray required = parameters.getJSONArray("required");
        assertEquals(1, required.size());
        assertEquals("query", required.get(0));

        JSONObject properties = parameters.getJSONObject("properties");
        assertEquals("string", properties.getJSONObject("query").get("type"));
        assertEquals("搜索关键词", properties.getJSONObject("query").get("description"));
        assertEquals("integer", properties.getJSONObject("limit").get("type"));
        assertEquals("返回条数", properties.getJSONObject("limit").get("description"));

        JSONObject calcParameters = schemas.getJSONObject(1)
                .getJSONObject("function")
                .getJSONObject("parameters");
        assertTrue(calcParameters.getJSONObject("properties").isEmpty());
        assertTrue(calcParameters.getJSONArray("required").isEmpty());
    }

    /**
     * 仅用于测试的工具实现。
     */
    private static final class StubTool extends Tool {

        private final List<ToolParameter> parameters;

        private StubTool(String name, String description, List<ToolParameter> parameters) {
            super(name, description);
            this.parameters = parameters;
        }

        @Override
        public String run(Map<String, Object> kwargs) {
            return "";
        }

        @Override
        public List<ToolParameter> get_parameters() {
            return parameters;
        }
    }
}
