package com.learn.javacode.core.tool;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletionException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * {@link AsyncToolExecutor} 的单元测试。
 */
class AsyncToolExecutorTest {

    @Test
    void executesTasksInParallelAndPreservesOrder() {
        ToolRegistry registry = new ToolRegistry();
        registry.register_tool(new EchoTool("echo"));
        registry.register_tool(new MyCalculatorTool());

        try (AsyncToolExecutor executor = new AsyncToolExecutor(registry)) {
            List<String> results = executor.executeToolsParallel(List.of(
                    new ToolTask("echo", "Python编程"),
                    new ToolTask("my_calculator", "2 + 2"),
                    new ToolTask("echo", "机器学习"),
                    new ToolTask("my_calculator", "sqrt(16)")));

            assertEquals(List.of("echo:Python编程", "4", "echo:机器学习", "4.0"), results);
        }
    }

    @Test
    void executesToolAsync() throws Exception {
        ToolRegistry registry = new ToolRegistry();
        registry.register_tool(new EchoTool("echo"));

        try (AsyncToolExecutor executor = new AsyncToolExecutor(registry, 2)) {
            assertEquals("echo:hi", executor.executeToolAsync("echo", "hi").get());
        }
    }

    @Test
    void executesTasksConcurrently() {
        CountDownLatch bothStarted = new CountDownLatch(2);
        ToolRegistry registry = new ToolRegistry();
        registry.register_tool(new Tool("barrier", "等待两个任务同时开始的工具") {
            @Override
            public String run(Map<String, Object> kwargs) {
                bothStarted.countDown();
                try {
                    if (!bothStarted.await(5, TimeUnit.SECONDS)) {
                        throw new IllegalStateException("任务未能并行执行");
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException("等待被中断", e);
                }
                return "done";
            }

            @Override
            public List<ToolParameter> get_parameters() {
                return List.of();
            }
        });

        try (AsyncToolExecutor executor = new AsyncToolExecutor(registry, 2)) {
            List<String> results = executor.executeToolsParallel(List.of(
                    new ToolTask("barrier", "a"),
                    new ToolTask("barrier", "b")));

            assertEquals(List.of("done", "done"), results);
        }
    }

    @Test
    void returnsEmptyListForNoTasks() {
        try (AsyncToolExecutor executor = new AsyncToolExecutor(new ToolRegistry())) {
            assertEquals(List.of(), executor.executeToolsParallel(List.of()));
        }
    }

    @Test
    void propagatesUnknownToolError() {
        try (AsyncToolExecutor executor = new AsyncToolExecutor(new ToolRegistry())) {
            CompletionException error = assertThrows(CompletionException.class,
                    () -> executor.executeToolsParallel(List.of(new ToolTask("missing", "hi"))));

            assertInstanceOf(IllegalArgumentException.class, error.getCause());
        }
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
}
