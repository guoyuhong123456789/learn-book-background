package com.learn.javacode.core;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * HelloAgents 配置类，对应 Python 版本中的 Config。
 * 配置创建后不可变；可通过 {@link #fromEnv()} 从环境变量或 .env 文件加载。
 */
public class Config {

    private static final String DEFAULT_MODEL = "gpt-3.5-turbo";

    private static final String DEFAULT_PROVIDER = "openai";

    private static final double DEFAULT_TEMPERATURE = 0.7;

    private static final String DEFAULT_LOG_LEVEL = "INFO";

    private static final int DEFAULT_MAX_HISTORY_LENGTH = 100;

    private final String defaultModel;

    private final String defaultProvider;

    private final double temperature;

    /** 最大 token 数，null 表示不限制。 */
    private final Integer maxTokens;

    private final boolean debug;

    private final String logLevel;

    private final int maxHistoryLength;

    /**
     * 使用全部默认值创建配置。
     */
    public Config() {
        this(DEFAULT_MODEL, DEFAULT_PROVIDER, DEFAULT_TEMPERATURE, null, false,
                DEFAULT_LOG_LEVEL, DEFAULT_MAX_HISTORY_LENGTH);
    }

    public Config(String defaultModel, String defaultProvider, double temperature, Integer maxTokens,
                  boolean debug, String logLevel, int maxHistoryLength) {
        if (isBlank(defaultModel)) {
            throw new IllegalArgumentException("默认模型不能为空。");
        }
        if (isBlank(defaultProvider)) {
            throw new IllegalArgumentException("默认服务商不能为空。");
        }
        if (isBlank(logLevel)) {
            throw new IllegalArgumentException("日志级别不能为空。");
        }
        if (maxTokens != null && maxTokens < 0) {
            throw new IllegalArgumentException("最大 token 数不能为负数。");
        }
        if (maxHistoryLength < 0) {
            throw new IllegalArgumentException("最大历史长度不能为负数。");
        }
        this.defaultModel = defaultModel;
        this.defaultProvider = defaultProvider;
        this.temperature = temperature;
        this.maxTokens = maxTokens;
        this.debug = debug;
        this.logLevel = logLevel;
        this.maxHistoryLength = maxHistoryLength;
    }

    /**
     * 从环境变量创建配置，未设置时回退到项目根目录的 .env 文件。
     * 只覆盖 DEBUG、LOG_LEVEL、TEMPERATURE、MAX_TOKENS，与 Python 版本保持一致。
     */
    public static Config fromEnv() {
        return new Config(
                DEFAULT_MODEL,
                DEFAULT_PROVIDER,
                envDouble("TEMPERATURE", DEFAULT_TEMPERATURE),
                envInt("MAX_TOKENS"),
                Boolean.parseBoolean(env("DEBUG", "false")),
                env("LOG_LEVEL", DEFAULT_LOG_LEVEL),
                DEFAULT_MAX_HISTORY_LENGTH
        );
    }

    public String getDefaultModel() {
        return defaultModel;
    }

    public String getDefaultProvider() {
        return defaultProvider;
    }

    public double getTemperature() {
        return temperature;
    }

    public Integer getMaxTokens() {
        return maxTokens;
    }

    public boolean isDebug() {
        return debug;
    }

    public String getLogLevel() {
        return logLevel;
    }

    public int getMaxHistoryLength() {
        return maxHistoryLength;
    }

    /**
     * 转换为字典，对应 Python 版本的 to_dict()。
     */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("defaultModel", defaultModel);
        map.put("defaultProvider", defaultProvider);
        map.put("temperature", temperature);
        map.put("maxTokens", maxTokens);
        map.put("debug", debug);
        map.put("logLevel", logLevel);
        map.put("maxHistoryLength", maxHistoryLength);
        return Collections.unmodifiableMap(map);
    }

    @Override
    public String toString() {
        return "Config{defaultModel=" + defaultModel
                + ", defaultProvider=" + defaultProvider
                + ", temperature=" + temperature
                + ", maxTokens=" + maxTokens
                + ", debug=" + debug
                + ", logLevel=" + logLevel
                + ", maxHistoryLength=" + maxHistoryLength + "}";
    }

    /**
     * 优先取进程环境变量，未设置时再读 .env 文件；都没有时返回默认值。
     */
    private static String env(String name, String defaultValue) {
        String value = System.getenv(name);
        if (isBlank(value)) {
            value = Dotenv.get(name);
        }
        return isBlank(value) ? defaultValue : value.trim();
    }

    private static Integer envInt(String name) {
        String value = env(name, null);
        if (value == null) {
            return null;
        }
        try {
            return Integer.valueOf(value);
        } catch (NumberFormatException e) {
            System.out.printf("⚠️ 环境变量 %s 的值 \"%s\" 不是合法整数，已忽略。%n", name, value);
            return null;
        }
    }

    private static double envDouble(String name, double defaultValue) {
        String value = env(name, null);
        if (value == null) {
            return defaultValue;
        }
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            System.out.printf("⚠️ 环境变量 %s 的值 \"%s\" 不是合法小数，使用默认值 %s。%n",
                    name, value, defaultValue);
            return defaultValue;
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
