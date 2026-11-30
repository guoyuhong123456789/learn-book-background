package com.learn.javacode.core.tool;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 异步工具执行器。
 * <p>
 * 对应 Python 版 {@code async_tool_executor.py} 中的 {@code AsyncToolExecutor}：
 * 用固定大小的线程池并行执行多个工具调用。Python 版依赖 {@code asyncio}，
 * Java 版用 {@link CompletableFuture} + {@link ExecutorService} 实现，
 * 同时保留“异步提交”和“并行执行并汇总结果”两种用法。
 * <p>
 * 实例持有线程池，使用完毕后应调用 {@link #close()}（或使用 try-with-resources）释放资源。
 */
public class AsyncToolExecutor implements AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(AsyncToolExecutor.class);

    /**
     * 默认线程数，与 Python 版的 {@code max_workers=4} 保持一致。
     */
    private static final int DEFAULT_MAX_WORKERS = 4;

    /**
     * 关闭时等待任务结束的最长时间。
     */
    private static final long SHUTDOWN_TIMEOUT_SECONDS = 5;

    private final ToolRegistry registry;

    private final ExecutorService executor;

    public AsyncToolExecutor(ToolRegistry registry) {
        this(registry, DEFAULT_MAX_WORKERS);
    }

    /**
     * @param registry   工具注册表
     * @param maxWorkers 线程池大小
     */
    public AsyncToolExecutor(ToolRegistry registry, int maxWorkers) {
        this.registry = Objects.requireNonNull(registry, "工具注册表不能为空");
        if (maxWorkers <= 0) {
            throw new IllegalArgumentException("最大线程数必须大于 0");
        }
        AtomicInteger counter = new AtomicInteger();
        ThreadFactory threadFactory = runnable -> {
            Thread thread = new Thread(runnable, "async-tool-" + counter.incrementAndGet());
            thread.setDaemon(true);
            return thread;
        };
        this.executor = Executors.newFixedThreadPool(maxWorkers, threadFactory);
    }

    /**
     * 异步执行单个工具。
     *
     * @param toolName  工具名称
     * @param inputData 工具输入
     * @return 工具执行结果的 future，异常以 {@link java.util.concurrent.CompletionException} 形式抛出
     */
    public CompletableFuture<String> executeToolAsync(String toolName, String inputData) {
        return CompletableFuture.supplyAsync(() -> registry.executeTool(toolName, inputData), executor);
    }

    /**
     * 并行执行多个工具任务，并等待全部完成。
     * <p>
     * 返回结果顺序与任务列表顺序一致，对应 Python 版 {@code asyncio.gather(*tasks)}。
     * 任意任务失败时整体抛出异常，其余任务仍会继续执行到结束。
     *
     * @param tasks 任务列表
     * @return 与任务一一对应的执行结果
     * @throws IllegalArgumentException 任务列表或其中的任务为空
     */
    public List<String> executeToolsParallel(List<ToolTask> tasks) {
        if (tasks == null) {
            throw new IllegalArgumentException("任务列表不能为空");
        }

        log.info("开始并行执行 {} 个工具任务", tasks.size());

        List<CompletableFuture<String>> futures = new ArrayList<>(tasks.size());
        for (ToolTask task : tasks) {
            if (task == null) {
                throw new IllegalArgumentException("任务不能为空");
            }
            futures.add(executeToolAsync(task.getToolName(), task.getInputData()));
        }

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        List<String> results = new ArrayList<>(futures.size());
        for (CompletableFuture<String> future : futures) {
            results.add(future.join());
        }

        log.info("所有工具任务执行完成");
        return results;
    }

    public ToolRegistry getRegistry() {
        return registry;
    }

    /**
     * 关闭线程池。先等待已有任务结束，超时后强制中断。
     */
    @Override
    public void close() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(SHUTDOWN_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
