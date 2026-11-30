package com.learn.javacode.core.tool;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 工具注册表
 */
public class ToolRegistry {

    private static final Logger log = LoggerFactory.getLogger(ToolRegistry.class);
    private Map<String, Tool> tools ;

    private Map<String, String> functions;


    public ToolRegistry() {
        tools = new LinkedHashMap<>();
        functions = new LinkedHashMap<>();
    }


    public Map<String, Tool> getTools() {
        return tools;
    }

    public void setTools(Map<String, Tool> tools) {
        this.tools = tools;
    }

    public Map<String, String> getFunctions() {
        return functions;
    }

    public void setFunctions(Map<String, String> functions) {
        this.functions = functions;
    }

    /**
     * 注册工具对象
     * @param tool
     */
    public void register_tool(Tool tool) {
        if (tool == null) {
            throw new IllegalArgumentException("工具不能为空。");
        }
        if (tools == null) {
            tools = new LinkedHashMap<>();
        }
        if ( tools.containsKey(tool.getName())) {
            log.warn("Tool already registered:{},将被覆盖! " , tool.getName());
        }
        this.tools.put(tool.getName(), tool);
        log.info("工具{}已注册。", tool.getName());
    }


    public void register_function(String name, String func) {
        if (functions == null) {
            functions = new LinkedHashMap<>();
        }
        if ( functions.containsKey(name)) {
            log.warn("警告：工具{}已存在。将被覆盖", name);
        }
        this.functions.put(name, func);
        log.info("工具{}已注册", name);
    }

    /**
     * 按工具名查表并执行，输入以 {@code input} 参数传入。
     * <p>
     * 对应 Python 版的 {@code registry.execute_tool(tool_name, input_data)}。
     *
     * @param toolName  工具名称
     * @param inputData 工具输入，null 视为空字符串
     * @return 工具执行结果，工具返回 null 时归一为空字符串
     * @throws IllegalArgumentException 工具不存在
     * @throws IllegalStateException    工具执行失败
     */
    public String executeTool(String toolName, String inputData) {
        Tool tool = tools == null ? null : tools.get(toolName);
        if (tool == null) {
            throw new IllegalArgumentException("未找到工具 '" + toolName + "'");
        }

        try {
            String result = tool.run(Map.of("input", inputData == null ? "" : inputData));
            // 工具可能返回 null，统一归一为空字符串
            return result == null ? "" : result;
        } catch (RuntimeException e) {
            throw new IllegalStateException("工具 '" + toolName + "' 执行失败: " + e.getMessage(), e);
        }
    }

    /**
     * 获取所有可用工具的格式化描述字符串。
     * <p>
     * 返回的文本可以直接拼接进 Agent 的系统提示词，让模型知道有哪些工具、每个工具的用途，
     * 以及调用时需要传哪些参数。工具按注册顺序输出，没有注册任何工具时返回空字符串。
     * <p>
     * 输出示例：
     * <pre>
     * - search: 搜索互联网
     *   参数: query(string，必需): 搜索关键词; limit(integer，可选): 返回条数
     * </pre>
     *
     * @return 格式化后的工具描述文本
     */
    public String getToolsDescription() {
        if (tools == null || tools.isEmpty()) {
            return "";
        }

        StringBuilder builder = new StringBuilder();
        for (Tool tool : tools.values()) {
            if (tool == null) {
                continue;
            }
            if (builder.length() > 0) {
                builder.append('\n');
            }
            builder.append("- ").append(tool.getName()).append(": ")
                    .append(tool.getDescription() == null ? "" : tool.getDescription());

            List<ToolParameter> parameters = tool.get_parameters();
            if (parameters == null || parameters.isEmpty()) {
                continue;
            }

            builder.append("\n  参数: ");
            for (int i = 0; i < parameters.size(); i++) {
                if (i > 0) {
                    builder.append("; ");
                }
                ToolParameter parameter = parameters.get(i);
                builder.append(parameter.getName())
                        .append('(').append(parameter.getType())
                        .append(Boolean.TRUE.equals(parameter.getRequired()) ? "，必需" : "，可选")
                        .append("): ")
                        .append(parameter.getDescription() == null ? "" : parameter.getDescription());
            }
        }
        return builder.toString();
    }

    /**
     * 转换为 OpenAI function calling schema 格式。
     * <p>
     * 用于 FunctionCallAgent，使工具能够被 OpenAI 原生 function calling 使用。
     * 返回值用 FastJSON2 的 {@link JSONArray} 包装，每个元素是
     * {@code {"type": "function", "function": {...}}}，{@code function.parameters}
     * 为 JSON Schema（{@code type/properties/required}），可直接序列化或并入请求体。
     * 没有注册任何工具时返回空数组；工具顺序与注册顺序一致。
     *
     * @return 符合 OpenAI function calling 标准的 schema 数组
     */
    public JSONArray to_openai_schema() {
        JSONArray schemas = new JSONArray();
        if (tools == null) {
            return schemas;
        }

        for (Tool tool : tools.values()) {
            if (tool == null) {
                continue;
            }

            JSONObject properties = new JSONObject();
            JSONArray required = new JSONArray();
            List<ToolParameter> parameters = tool.get_parameters();
            if (parameters != null) {
                for (ToolParameter parameter : parameters) {
                    if (parameter == null || parameter.getName() == null || parameter.getName().isBlank()) {
                        continue;
                    }
                    JSONObject property = JSONObject.of(
                            "type", parameter.getType(),
                            "description", parameter.getDescription());
                    properties.put(parameter.getName(), property);
                    if (Boolean.TRUE.equals(parameter.getRequired())) {
                        required.add(parameter.getName());
                    }
                }
            }

            JSONObject function = JSONObject.of(
                    "name", tool.getName(),
                    "description", tool.getDescription(),
                    "parameters", JSONObject.of(
                            "type", "object",
                            "properties", properties,
                            "required", required));


            schemas.add(JSONObject.of("type", "function", "function", function));
        }
        return schemas;
    }

    /**
     * {@link #to_openai_schema()} 的 Java 命名风格别名。
     */
    public JSONArray toOpenAiSchema() {
        return to_openai_schema();
    }






    








}
