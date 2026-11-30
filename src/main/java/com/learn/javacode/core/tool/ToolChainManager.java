package com.learn.javacode.core.tool;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 工具链管理器。
 * <p>
 * 对应 Python 版 {@code tool_chain_manager.py} 中的 {@code ToolChainManager}：
 * 统一注册、查找并执行工具链。工具链不存在时抛出异常，而不是返回错误文本。
 */
public class ToolChainManager {

    private static final Logger log = LoggerFactory.getLogger(ToolChainManager.class);

    private final ToolRegistry registry;

    private final Map<String, ToolChain> chains = new LinkedHashMap<>();

    public ToolChainManager(ToolRegistry registry) {
        this.registry = Objects.requireNonNull(registry, "工具注册表不能为空");
    }

    /**
     * 注册工具链，同名时覆盖并打印警告。
     */
    public void registerChain(ToolChain chain) {
        Objects.requireNonNull(chain, "工具链不能为空");
        if (chains.containsKey(chain.getName())) {
            log.warn("工具链 '{}' 已存在，将被覆盖", chain.getName());
        }
        chains.put(chain.getName(), chain);
        log.info("工具链 '{}' 已注册", chain.getName());
    }

    /**
     * 执行指定的工具链，不携带额外上下文。
     *
     * @param chainName 工具链名称
     * @param inputData 初始输入
     * @return 最后一步的执行结果
     */
    public String executeChain(String chainName, String inputData) {
        return executeChain(chainName, inputData, Map.of());
    }

    /**
     * 执行指定的工具链。
     *
     * @param chainName 工具链名称
     * @param inputData 初始输入
     * @param context   额外上下文，可为 null
     * @return 最后一步的执行结果
     * @throws IllegalArgumentException 工具链不存在
     */
    public String executeChain(String chainName, String inputData, Map<String, Object> context) {
        ToolChain chain = chains.get(chainName);
        if (chain == null) {
            throw new IllegalArgumentException("工具链 '" + chainName + "' 不存在");
        }
        return chain.execute(registry, inputData, context);
    }

    /**
     * 列出所有已注册的工具链名称，保持注册顺序。
     */
    public List<String> listChains() {
        return List.copyOf(chains.keySet());
    }

    public ToolRegistry getRegistry() {
        return registry;
    }
}
