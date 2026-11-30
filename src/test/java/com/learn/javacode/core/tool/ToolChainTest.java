package com.learn.javacode.core.tool;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link ToolChain} 与 {@link ToolChainManager} 的单元测试。
 */
class ToolChainTest {

    @Test
    void usesDefaultOutputKeysAndReturnsLastResult() {
        ToolChain chain = new ToolChain("echo_chain", "回显测试");
        chain.addStep("echo", "{input}");
        chain.addStep("echo", "{step_0_result}");

        assertEquals("step_0_result", chain.getSteps().get(0).getOutputKey());
        assertEquals("step_1_result", chain.getSteps().get(1).getOutputKey());
        assertEquals("echo:echo:hello", chain.execute(registry(new EchoTool("echo")), "hello"));
    }

    @Test
    void supportsCustomOutputKeyAndExtraContext() {
        ToolChain chain = new ToolChain("context_chain", "上下文测试");
        chain.addStep("echo", "{input}{suffix}", "first");

        String result = chain.execute(registry(new EchoTool("echo")), "hi",
                Map.of("suffix", "!"));

        assertEquals("echo:hi!", result);
    }

    @Test
    void doesNotMutateCallerContext() {
        Map<String, Object> context = new HashMap<>();
        context.put("input", "原值");

        ToolChain chain = new ToolChain("immutable_chain", "上下文不可变测试");
        chain.addStep("echo", "{input}");
        chain.execute(registry(new EchoTool("echo")), "新值", context);

        assertEquals(Map.of("input", "原值"), context);
    }

    @Test
    void handlesDollarAndBackslashInReplacedValues() {
        ToolChain chain = new ToolChain("escape_chain", "特殊字符测试");
        chain.addStep("raw", "{input}", "raw_result");
        chain.addStep("echo", "{raw_result}");

        String result = chain.execute(
                registry(new ConstantTool("raw", "$100\\ok"), new EchoTool("echo")), "ignored");

        assertEquals("echo:$100\\ok", result);
    }

    @Test
    void treatsNullInitialInputAndNullResultAsEmpty() {
        ToolChain chain = new ToolChain("null_chain", "空值测试");
        chain.addStep("null_tool", "{input}", "null_result");
        chain.addStep("echo", "{null_result}");

        String result = chain.execute(registry(new ConstantTool("null_tool", null),
                new EchoTool("echo")), null);

        assertEquals("echo:", result);
    }

    @Test
    void throwsWhenTemplateVariableMissing() {
        ToolChain chain = new ToolChain("missing_var", "缺失变量");
        chain.addStep("echo", "{missing}");

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> chain.execute(registry(new EchoTool("echo")), "hi"));

        assertTrue(error.getMessage().contains("missing"));
    }

    @Test
    void throwsWhenToolNotRegistered() {
        ToolChain chain = new ToolChain("missing_tool", "缺失工具");
        chain.addStep("unknown", "{input}");

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> chain.execute(registry(), "hi"));

        assertTrue(error.getMessage().contains("unknown"));
    }

    @Test
    void throwsWhenChainHasNoSteps() {
        ToolChain chain = new ToolChain("empty_chain", "空链");

        assertThrows(IllegalStateException.class,
                () -> chain.execute(registry(new EchoTool("echo")), "hi"));
    }

    @Test
    void wrapsToolFailure() {
        ToolChain chain = new ToolChain("failing_chain", "失败工具");
        chain.addStep("failing", "{input}");

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> chain.execute(registry(new FailingTool("failing")), "hi"));

        assertTrue(error.getMessage().contains("failing"));
        assertInstanceOf(IllegalStateException.class, error.getCause());
    }

    @Test
    void rejectsBlankStepConfiguration() {
        ToolChain chain = new ToolChain("invalid_chain", "非法配置");

        assertThrows(IllegalArgumentException.class, () -> chain.addStep(" ", "{input}"));
        assertThrows(IllegalArgumentException.class, () -> chain.addStep("echo", null));
        assertThrows(IllegalArgumentException.class, () -> chain.addStep("echo", "{input}", " "));
        assertThrows(IllegalArgumentException.class, () -> new ToolChain(" ", ""));
    }

    @Test
    void createsResearchChainWithExpectedSteps() {
        ToolChain chain = ToolChain.createResearchChain();

        assertEquals("research_and_calculate", chain.getName());
        assertEquals(List.of(
                new ToolChain.Step("search", "{input}", "search_result"),
                new ToolChain.Step("my_calculator", "根据以下信息计算相关数值:{search_result}",
                        "calculation_result")),
                chain.getSteps());
    }

    @Test
    void registersAndExecutesChains() {
        ToolChain chain = new ToolChain("echo_chain", "回显测试");
        chain.addStep("echo", "{input}");
        ToolChainManager manager = new ToolChainManager(registry(new EchoTool("echo")));

        manager.registerChain(chain);

        assertEquals(List.of("echo_chain"), manager.listChains());
        assertEquals("echo:hi", manager.executeChain("echo_chain", "hi"));
    }

    @Test
    void replacesChainWithSameName() {
        ToolChain first = new ToolChain("same_name", "第一个");
        first.addStep("echo", "{input}");
        ToolChain second = new ToolChain("same_name", "第二个");
        second.addStep("raw", "{input}");

        ToolChainManager manager = new ToolChainManager(
                registry(new EchoTool("echo"), new ConstantTool("raw", "raw_result")));
        manager.registerChain(first);
        manager.registerChain(second);

        assertEquals(List.of("same_name"), manager.listChains());
        assertEquals("raw_result", manager.executeChain("same_name", "hi"));
    }

    @Test
    void throwsWhenChainNotRegistered() {
        ToolChainManager manager = new ToolChainManager(registry());

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> manager.executeChain("missing", "hi"));

        assertTrue(error.getMessage().contains("missing"));
    }

    private static ToolRegistry registry(Tool... tools) {
        ToolRegistry registry = new ToolRegistry();
        for (Tool tool : tools) {
            registry.register_tool(tool);
        }
        return registry;
    }

    /**
     * 回显工具，返回 {@code echo:输入}。
     */
    private static final class EchoTool extends Tool {

        private EchoTool(String name) {
            super(name, "回显工具");
        }

        @Override
        public String run(Map<String, Object> kwargs) {
            Object input = kwargs == null ? null : kwargs.get("input");
            return "echo:" + (input == null ? "" : input);
        }

        @Override
        public List<ToolParameter> get_parameters() {
            return List.of();
        }
    }

    /**
     * 固定返回指定内容的工具。
     */
    private static final class ConstantTool extends Tool {

        private final String value;

        private ConstantTool(String name, String value) {
            super(name, "固定结果工具");
            this.value = value;
        }

        @Override
        public String run(Map<String, Object> kwargs) {
            return value;
        }

        @Override
        public List<ToolParameter> get_parameters() {
            return List.of();
        }
    }

    /**
     * 总是抛异常的工具。
     */
    private static final class FailingTool extends Tool {

        private FailingTool(String name) {
            super(name, "失败工具");
        }

        @Override
        public String run(Map<String, Object> kwargs) {
            throw new IllegalStateException("模拟失败");
        }

        @Override
        public List<ToolParameter> get_parameters() {
            return List.of();
        }
    }
}
