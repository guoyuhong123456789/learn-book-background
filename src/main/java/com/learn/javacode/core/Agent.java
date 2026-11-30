package com.learn.javacode.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Agent 基类，对应 Python 版本中的 Agent(ABC)。
 * 子类需要实现 {@link #run(String, Map)} 来定义具体的行为。
 */
public abstract class Agent {

    public final String name;

    public final HelloAgentsLLM llm;

    /** 系统提示词，可为 null。 */
    private final String systemPrompt;

    private final Config config;

    private final List<Message> history = new ArrayList<>();

    protected Agent(String name, HelloAgentsLLM llm) {
        this(name, llm, null, null);
    }

    protected Agent(String name, HelloAgentsLLM llm, String systemPrompt) {
        this(name, llm, systemPrompt, null);
    }

    protected Agent(String name, HelloAgentsLLM llm, String systemPrompt, Config config) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Agent 名称不能为空。");
        }
        if (llm == null) {
            throw new IllegalArgumentException("LLM 客户端不能为空。");
        }
        this.name = name;
        this.llm = llm;
        this.systemPrompt = systemPrompt;
        this.config = config == null ? new Config() : config;
    }

    /**
     * 运行 Agent。
     *
     * @param inputText 输入文本
     * @param kwargs    额外参数，对应 Python 版本中的 **kwargs
     * @return Agent 的输出
     */
    public abstract String run(String inputText,Integer max_tool_iterations, Map<String, Object> kwargs);

    /**
     * 不带额外参数运行 Agent。
     */
    public String run(String inputText) {
        return run(inputText,3, Map.of());
    }

    /**
     * 添加消息到历史记录。
     */
    public void addMessage(Message message) {
        if (message == null) {
            throw new IllegalArgumentException("消息不能为空。");
        }
        history.add(message);
    }

    /**
     * 清空历史记录。
     */
    public void clearHistory() {
        history.clear();
    }

    /**
     * 获取历史记录的副本，调用方修改副本不会影响内部历史。
     */
    public List<Message> getHistory() {
        return List.copyOf(history);
    }

    public String getName() {
        return name;
    }

    public HelloAgentsLLM getLlm() {
        return llm;
    }

    /**
     * 系统提示词，未设置时返回 null；需要 Optional 语义时用 {@code Optional.ofNullable} 包一层。
     */
    public String getSystemPrompt() {
        return systemPrompt;
    }

    public Config getConfig() {
        return config;
    }

    @Override
    public String toString() {
        return "Agent(name=" + name + ", provider=" + llm.getProvider() + ")";
    }
}
