package com.learn.javacode.core;

import com.learn.javacode.core.tool.ToolCall;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MySimpleAgent extends Agent {

    private static final Logger log = LoggerFactory.getLogger(MySimpleAgent.class);

    /** 工具调用表达式：[TOOL_CALL:工具名:参数] */
    private static final Pattern TOOL_CALL_PATTERN = Pattern.compile("\\[TOOL_CALL:([^:]+):([^\\]]+)]");

    /** 工具注册表：工具名 -> 执行函数，函数入参为工具调用中的参数字符串。 */
    private final Map<String, Function<String, String>> tool_registry;

    private boolean enable_tool_calling;

    protected MySimpleAgent(String name, HelloAgentsLLM llm, String systemPrompt, Config config,
                            Map<String, Function<String, String>> tool_registry, boolean enable_tool_calling) {
        super(name, llm, systemPrompt, config);
        this.tool_registry = tool_registry == null ? Map.of() : Map.copyOf(tool_registry);
        this.enable_tool_calling = enable_tool_calling;
        log.info("Agent {} is ready", name);
    }

    @Override
    public String run(String inputText, Integer max_tool_iterations, Map<String, Object> kwargs) {

        log.info("agent-{} 正在处理：{}", getName(), inputText);

        List<Message> messages = new ArrayList<>();

        // 添加系统消息
        String systemPrompt = this.getSystemPrompt();
        if (systemPrompt != null && !systemPrompt.isBlank()) {
            messages.add(new Message(systemPrompt, MessageRole.SYSTEM));
        }

        // 添加历史消息
        messages.addAll(this.getHistory());

        // 添加当前用户消息
        messages.add(new Message(inputText, MessageRole.USER));

        // 如果没有启用工具调用，使用简单对话逻辑
        if (!this.enable_tool_calling) {
            String response = llm.think(messages);
            this.addMessage(new Message(inputText, MessageRole.USER));
            this.addMessage(new Message(response, MessageRole.ASSISTANT));
            log.info("agent-{}响应完成！", this.getName());
            return response;
        }

        // 支持多轮工具调用
        return run_with_tools(messages, inputText, max_tool_iterations, kwargs);
    }

    /**
     * 支持工具调用的运行逻辑
     */
    public String run_with_tools(List<Message> messages, String inputText, Integer max_tool_iterations,
                                 Map<String, Object> kwargs) {
        int maxIterations = max_tool_iterations == null ? 3 : max_tool_iterations;
        int current_iteration = 0;
        String final_response = "";

        while (current_iteration < maxIterations) {
            // 调用 llm
            String response = llm.think(messages);
            if (response == null) {
                response = "";
            }

            // 检查是否有工具调用
            List<ToolCall> toolCalls = parse_tool_calls(response);
            if (!toolCalls.isEmpty()) {
                log.warn("agent-{} 第 {} 轮检测到 {} 个工具调用", getName(), current_iteration + 1, toolCalls.size());
                List<String> tool_results = new ArrayList<>();

                String clean_response = response;

                for (ToolCall toolCall : toolCalls) {
                    String result = execute_tool_call(toolCall.getToolName(), toolCall.getParameters());
                    tool_results.add(result);
                    // 从响应中移除工具调用标记
                    clean_response = clean_response.replace(toolCall.getOriginal(), "");
                }

                // 构建包含工具结果的消息
                messages.add(new Message(clean_response, MessageRole.ASSISTANT));

                // 添加工具结果
                String tool_results_text = String.join("\n\n", tool_results);
                messages.add(new Message("工具执行结果:\n" + tool_results_text + "\n\n请基于这些结果给出完整的回答。",
                        MessageRole.USER));

                current_iteration++;
                continue;
            }

            // 没有工具调用，这是最终回答
            final_response = response;
            break;
        }

        // 如果超过最大迭代次数，获取最后一次回答
        if (current_iteration >= maxIterations && final_response.isEmpty()) {
            final_response = llm.think(messages);
            if (final_response == null) {
                final_response = "";
            }
        }

        // 保存到历史记录
        this.addMessage(new Message(inputText, MessageRole.USER));
        this.addMessage(new Message(final_response, MessageRole.ASSISTANT));
        log.info("agent-{}响应完成！", getName());

        return final_response;
    }

    /**
     * 执行一次工具调用。
     * <p>
     * 对应 Python 的 {@code _execute_tool_call}：未配置注册表、工具不存在或执行抛异常时，
     * 返回一条带错误提示的文本，而不是中断整个对话。
     *
     * @param toolName   工具名
     * @param parameters 工具参数原文
     * @return 工具执行结果文本
     */
    public String execute_tool_call(String toolName, String parameters) {
        if (this.tool_registry.isEmpty()) {
            return "❌ 错误:未配置工具注册表";
        }

        Function<String, String> tool = this.tool_registry.get(toolName);
        if (tool == null) {
            return "❌ 错误:未找到工具 '" + toolName + "'";
        }

        try {
            String result = tool.apply(parameters);
            return "🔧 工具 " + toolName + " 执行结果:\n" + result;
        } catch (Exception e) {
            log.warn("agent-{} 执行工具 {} 失败", getName(), toolName, e);
            return "❌ 工具调用失败:" + e.getMessage();
        }
    }

    /**
     * 解析文本中的工具调用。
     * <p>
     * 对应 Python 的 {@code re.findall(r'\[TOOL_CALL:([^:]+):([^\]]+)\]', text)}：
     * 提取所有 {@code [TOOL_CALL:工具名:参数]}，并去掉工具名和参数首尾空白。
     *
     * @param text 模型输出，可为 null
     * @return 解析出的工具调用，没有匹配时返回空列表
     */
    List<ToolCall> parse_tool_calls(String text) {
        if (text == null || text.isEmpty()) {
            return List.of();
        }

        List<ToolCall> toolCalls = new ArrayList<>();
        Matcher matcher = TOOL_CALL_PATTERN.matcher(text);
        while (matcher.find()) {
            String toolName = matcher.group(1).trim();
            String parameters = matcher.group(2).trim();
            toolCalls.add(new ToolCall(toolName, parameters, matcher.group()));
        }
        return toolCalls;
    }
}
