package com.learn.javacode.core.tool;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 工具链 - 支持多个工具的顺序执行。
 * <p>
 * 对应 Python 版 {@code tool_chain_manager.py} 中的 {@code ToolChain}：
 * 每一步的输入是一个模板字符串，模板中的 {@code {变量名}} 会被替换成上下文里的值；
 * 每一步的执行结果会以 {@code outputKey} 为键写回上下文，供后续步骤引用。
 * 与 Python 版不同的是，Java 版在配置或执行出错时直接抛出异常，而不是返回带 ❌ 的文本。
 */
public class ToolChain {

    private static final Logger log = LoggerFactory.getLogger(ToolChain.class);

    /**
     * 模板变量占位符，例如 {@code {input}}、{@code {search_result}}。
     */
    private static final Pattern TEMPLATE_VARIABLE = Pattern.compile("\\{([A-Za-z0-9_]+)}");

    /**
     * 日志中展示的输入预览长度。
     */
    private static final int PREVIEW_LENGTH = 50;

    private final String name;

    private final String description;

    private final List<Step> steps = new ArrayList<>();

    public ToolChain(String name, String description) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("工具链名称不能为空");
        }
        this.name = name;
        this.description = description;
    }

    /**
     * 添加工具执行步骤，输出键名默认为 {@code step_{索引}_result}。
     *
     * @param toolName      工具名称
     * @param inputTemplate 输入模板，支持 {@code {变量名}} 替换
     */
    public void addStep(String toolName, String inputTemplate) {
        addStep(toolName, inputTemplate, "step_" + steps.size() + "_result");
    }

    /**
     * 添加工具执行步骤。
     *
     * @param toolName      工具名称
     * @param inputTemplate 输入模板，支持 {@code {变量名}} 替换
     * @param outputKey     输出结果的键名，用于后续步骤引用
     */
    public void addStep(String toolName, String inputTemplate, String outputKey) {
        if (toolName == null || toolName.isBlank()) {
            throw new IllegalArgumentException("工具名称不能为空");
        }
        if (inputTemplate == null) {
            throw new IllegalArgumentException("输入模板不能为空");
        }
        if (outputKey == null || outputKey.isBlank()) {
            throw new IllegalArgumentException("输出键名不能为空");
        }
        steps.add(new Step(toolName, inputTemplate, outputKey));
    }

    /**
     * 执行工具链，不携带额外上下文。
     *
     * @param registry     工具注册表
     * @param initialInput 初始输入，会以 {@code input} 为键写入上下文
     * @return 最后一步的执行结果
     */
    public String execute(ToolRegistry registry, String initialInput) {
        return execute(registry, initialInput, Map.of());
    }

    /**
     * 执行工具链。
     * <p>
     * 每一步按顺序执行，模板中的变量从上下文取值；结果写入以 {@code outputKey} 为键的上下文。
     * 传入的 {@code context} 不会被修改。
     *
     * @param registry     工具注册表
     * @param initialInput 初始输入，会以 {@code input} 为键写入上下文
     * @param context      额外上下文，可为 null
     * @return 最后一步的执行结果
     * @throws IllegalArgumentException 工具不存在或模板变量缺失
     * @throws IllegalStateException    工具链没有步骤或工具执行失败
     */
    public String execute(ToolRegistry registry, String initialInput, Map<String, Object> context) {
        if (registry == null) {
            throw new IllegalArgumentException("工具注册表不能为空");
        }
        if (steps.isEmpty()) {
            throw new IllegalStateException("工具链 '" + name + "' 没有可执行步骤");
        }

        Map<String, Object> variables = new LinkedHashMap<>();
        if (context != null) {
            variables.putAll(context);
        }
        // 与 Python 版一致：初始输入覆盖同名的 input
        variables.put("input", initialInput == null ? "" : initialInput);

        log.debug("开始执行工具链: {}", name);

        String result = "";
        for (int i = 0; i < steps.size(); i++) {
            Step step = steps.get(i);
            String toolInput = render(step.getInputTemplate(), variables);

            log.debug("工具链 '{}' 步骤 {}: 使用 {} 处理 '{}'",
                    name, i + 1, step.getToolName(), preview(toolInput));

            result = registry.executeTool(step.getToolName(), toolInput);
            variables.put(step.getOutputKey(), result);

            log.debug("工具链 '{}' 步骤 {} 完成，结果长度: {}", name, i + 1, result.length());
        }

        log.debug("工具链 '{}' 执行完成", name);
        return result;
    }

    /**
     * 替换模板中的 {@code {变量名}}。
     * <p>
     * 不能使用 {@link String#format}（它只认 {@code %s}），也不能使用
     * {@code MessageFormat}（它会吞掉单引号），因此这里用正则逐个替换。
     */
    private static String render(String template, Map<String, Object> variables) {
        Matcher matcher = TEMPLATE_VARIABLE.matcher(template);
        StringBuilder builder = new StringBuilder();
        while (matcher.find()) {
            String key = matcher.group(1);
            if (!variables.containsKey(key)) {
                throw new IllegalArgumentException("模板变量 '" + key + "' 未找到");
            }
            Object value = variables.get(key);
            // quoteReplacement 处理值中的 $ 和反斜杠
            matcher.appendReplacement(builder,
                    Matcher.quoteReplacement(value == null ? "" : value.toString()));
        }
        matcher.appendTail(builder);
        return builder.toString();
    }

    private static String preview(String text) {
        if (text.length() <= PREVIEW_LENGTH) {
            return text;
        }
        return text.substring(0, PREVIEW_LENGTH) + "...";
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 返回不可变的步骤列表，便于查看和测试。
     */
    public List<Step> getSteps() {
        return List.copyOf(steps);
    }

    /**
     * 创建一个研究工具链：搜索 -> 计算 -> 总结。
     * <p>
     * 注意：本仓库没有内置 {@code search} 工具，执行前需要自行注册同名工具。
     */
    public static ToolChain createResearchChain() {
        ToolChain chain = new ToolChain("research_and_calculate", "搜索信息并进行相关计算");
        chain.addStep("search", "{input}", "search_result");
        chain.addStep("my_calculator", "根据以下信息计算相关数值:{search_result}", "calculation_result");
        return chain;
    }

    /**
     * 一个执行步骤。
     */
    public static class Step {

        private final String toolName;

        private final String inputTemplate;

        private final String outputKey;

        /**
         * @param toolName      工具名称
         * @param inputTemplate 输入模板
         * @param outputKey     输出结果的键名
         */
        public Step(String toolName, String inputTemplate, String outputKey) {
            this.toolName = toolName;
            this.inputTemplate = inputTemplate;
            this.outputKey = outputKey;
        }

        public String getToolName() {
            return toolName;
        }

        public String getInputTemplate() {
            return inputTemplate;
        }

        public String getOutputKey() {
            return outputKey;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof Step)) {
                return false;
            }
            Step other = (Step) o;
            return Objects.equals(toolName, other.toolName)
                    && Objects.equals(inputTemplate, other.inputTemplate)
                    && Objects.equals(outputKey, other.outputKey);
        }

        @Override
        public int hashCode() {
            return Objects.hash(toolName, inputTemplate, outputKey);
        }

        @Override
        public String toString() {
            return "Step{toolName='" + toolName + "', inputTemplate='" + inputTemplate
                    + "', outputKey='" + outputKey + "'}";
        }
    }
}
