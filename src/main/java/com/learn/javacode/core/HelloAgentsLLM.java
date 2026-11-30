package com.learn.javacode.core;

import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.core.http.StreamResponse;
import com.openai.models.ChatCompletionAssistantMessageParam;
import com.openai.models.ChatCompletionChunk;
import com.openai.models.ChatCompletionCreateParams;
import com.openai.models.ChatCompletionMessageParam;
import com.openai.models.ChatCompletionSystemMessageParam;
import com.openai.models.ChatCompletionUserMessageParam;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 为本书 "Hello Agents" 定制的 LLM 客户端。
 * 它用于调用任何兼容 OpenAI 接口的服务，并默认使用流式响应。
 */
public class HelloAgentsLLM implements AutoCloseable {

    /** 默认超时时间（秒） */
    private static final int DEFAULT_TIMEOUT = 60;

    private final String model;

    private final String provider;

    private final OpenAIClient client;






    /**
     * 初始化客户端。优先使用传入参数，如果未提供，则从环境变量或 .env 文件加载。
     *
     * @param model   模型 ID，为空时读 LLM_MODEL_ID
     * @param apiKey  API 密钥，为空时读 LLM_API_KEY
     * @param baseUrl 服务地址，为空时读 LLM_BASE_URL
     * @param timeout 超时时间（秒），为空时读 LLM_TIMEOUT，默认 60
     */
    public HelloAgentsLLM(String model, String apiKey, String baseUrl, Integer timeout,String provider) {
        this.model = isBlank(model) ? env("LLM_MODEL_ID") : model;
        String key = isBlank(apiKey) ? env("LLM_API_KEY") : apiKey;
        String url = isBlank(baseUrl) ? env("LLM_BASE_URL") : baseUrl;
        this.provider = isBlank(provider) ? env("PROVIDER_ID") : provider;
        int seconds = timeout != null && timeout > 0 ? timeout : envInt("LLM_TIMEOUT", DEFAULT_TIMEOUT);

        if (isBlank(this.model) || isBlank(key) || isBlank(url)) {
            throw new IllegalArgumentException("模型ID、API密钥和服务地址必须被提供或在.env文件中定义。");
        }
        this.client = OpenAIOkHttpClient.builder()
                .apiKey(key)
                .baseUrl(url)
                .timeout(Duration.ofSeconds(seconds))
                .build();
    }



    public HelloAgentsLLM(String model, String apiKey, String baseUrl, Integer timeout) {
        this(model, apiKey, baseUrl, timeout, "auto");
    }





    public String getModel() {
        return model;
    }

    public String getProvider() {
        return provider;
    }

    /**
     * 调用大语言模型进行思考，并返回其响应。
     */
    public String think(List<Map<String, String>> messages) {
        return think(messages, 0.0);
    }

    /**
     * 调用大语言模型进行思考，并返回其响应。
     *
     * @param messages    消息列表，每条消息包含 role 和 content
     * @param temperature 采样温度
     * @return 模型完整回复；调用失败时返回 null
     */
    public String think(List<Map<String, String>> messages, double temperature) {
        System.out.printf("🧠 正在调用 %s 模型...%n", model);

        ChatCompletionCreateParams params = ChatCompletionCreateParams.builder()
                .model(model)
                .messages(toMessageParams(messages))
                .temperature(temperature)
                .build();

        StringBuilder collected = new StringBuilder();
        try (StreamResponse<ChatCompletionChunk> response =
                     client.chat().completions().createStreaming(params)) {
            // 处理流式响应
            System.out.println("✅ 大语言模型响应成功:");
            response.stream().forEach(chunk -> {
                if (chunk.choices().isEmpty()) {
                    return;
                }
                String content = chunk.choices().get(0).delta().content().orElse("");
                if (content.isEmpty()) {
                    return;
                }
                System.out.print(content);
                System.out.flush();
                collected.append(content);
            });
            System.out.println(); // 在流式输出结束后换行
            return collected.toString();
        } catch (Exception e) {
            System.out.printf("❌ 调用LLM API时发生错误: %s%n", e.getMessage());
            return null;
        }
    }

    /**
     * 用一条用户消息调用模型。
     */
    public String think(String prompt) {
        return think(prompt, 0.0);
    }

    /**
     * 用一条用户消息调用模型。
     *
     * @param prompt      用户输入
     * @param temperature 采样温度
     */
    public String think(String prompt, double temperature) {
        return think(List.of(Map.of("role", "user", "content", prompt)), temperature);
    }

    /**
     * 用「系统提示词 + 用户输入」调用模型。
     */
    public String think(String systemPrompt, String prompt) {
        return think(systemPrompt, prompt, 0.0);
    }

    /**
     * 用「系统提示词 + 用户输入」调用模型。系统提示词为空时只发用户消息。
     */
    public String think(String systemPrompt, String prompt, double temperature) {
        List<Map<String, String>> messages = new ArrayList<>(2);
        if (!isBlank(systemPrompt)) {
            messages.add(Map.of("role", "system", "content", systemPrompt));
        }
        messages.add(Map.of("role", "user", "content", prompt));
        return think(messages, temperature);
    }

    /**
     * 用 {@link Message} 集合调用模型。
     * <p>
     * 这里用 {@code Collection} 而不是 {@code List}：{@code List<Message>} 和
     * {@code List<Map<String, String>>} 的泛型擦除结果相同（都是 {@code List}），
     * 同一个类里不能同时存在，换成 {@code Collection} 才能构成合法的重载。
     */
    public String think(Collection<Message> messages) {
        return think(messages, 0.0);
    }

    /**
     * 用 {@link Message} 集合调用模型。
     *
     * @param messages    消息集合
     * @param temperature 采样温度
     */
    public String think(Collection<Message> messages, double temperature) {
        if (messages == null || messages.isEmpty()) {
            throw new IllegalArgumentException("消息列表不能为空。");
        }
        List<Map<String, String>> payload = messages.stream().map(Message::toMap).toList();
        return think(payload, temperature);
    }

    /**
     * 把 role/content 形式的 Map 转成 SDK 需要的消息参数。
     */
    private static List<ChatCompletionMessageParam> toMessageParams(List<Map<String, String>> messages) {
        if (messages == null || messages.isEmpty()) {
            throw new IllegalArgumentException("消息列表不能为空。");
        }

        List<ChatCompletionMessageParam> params = new ArrayList<>(messages.size());
        for (Map<String, String> message : messages) {
            String role = message.getOrDefault("role", "user");
            String content = message.getOrDefault("content", "");
            switch (role.toLowerCase()) {
                case "system" -> params.add(ChatCompletionMessageParam.ofSystem(
                        ChatCompletionSystemMessageParam.builder().content(content).build()));
                case "assistant" -> params.add(ChatCompletionMessageParam.ofAssistant(
                        ChatCompletionAssistantMessageParam.builder().content(content).build()));
                case "user" -> params.add(ChatCompletionMessageParam.ofUser(
                        ChatCompletionUserMessageParam.builder().content(content).build()));
                default -> throw new IllegalArgumentException("不支持的消息角色: " + role);
            }
        }
        return params;
    }

    /**
     * 优先取进程环境变量，未设置时再读项目根目录下的 .env 文件。
     */
    private static String env(String name) {
        String value = System.getenv(name);
        return isBlank(value) ? Dotenv.get(name) : value;
    }

    private static int envInt(String name, int defaultValue) {
        String value = env(name);
        if (isBlank(value)) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    @Override
    public void close() {
        client.close();
    }
}
