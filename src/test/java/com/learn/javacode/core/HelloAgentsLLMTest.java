package com.learn.javacode.core;

import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * HelloAgentsLLM 的单元测试：用一个本地 HttpServer 模拟兼容 OpenAI 接口的服务。
 */
class HelloAgentsLLMTest {

    private HttpServer server;

    @AfterEach
    void stopServer() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void thinkCollectsStreamedContent() throws IOException {
        startServer("/v1/chat/completions", sseHandler("Hello", " world"));

        try (HelloAgentsLLM llm = new HelloAgentsLLM("test-model", "sk-test", baseUrl(), 20)) {
            String reply = llm.think(List.of(
                    Map.of("role", "system", "content", "You are helpful."),
                    Map.of("role", "user", "content", "Say hello")
            ));

            assertEquals("Hello world", reply);
        }
    }

    @Test
    void thinkReturnsNullWhenApiFails() throws IOException {
        startServer("/v1/chat/completions", jsonHandler(400, "{\"error\":{\"message\":\"请求被拒绝\"}}"));

        try (HelloAgentsLLM llm = new HelloAgentsLLM("test-model", "sk-test", baseUrl(), 20)) {
            String reply = llm.think(List.of(Map.of("role", "user", "content", "hi")));

            assertNull(reply, "调用失败时应返回 null");
        }
    }

    @Test
    void thinkRejectsEmptyMessages() {
        // 消息校验在发请求之前，不需要真实服务
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> newInstanceAndThink(List.of()));
        assertEquals("消息列表不能为空。", error.getMessage());
    }

    @Test
    void thinkRejectsUnsupportedRole() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> newInstanceAndThink(List.of(Map.of("role", "tool", "content", "x"))));
        assertEquals("不支持的消息角色: tool", error.getMessage());
    }

    @Test
    void constructorFailsWhenConfigMissing() {
        Assumptions.assumeTrue(envMissing("LLM_MODEL_ID") && envMissing("LLM_API_KEY") && envMissing("LLM_BASE_URL")
                        && !Files.exists(Path.of(".env")),
                "已通过环境变量或 .env 配置 LLM_* 时跳过该用例");

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> new HelloAgentsLLM(null, null, null, null));
        assertEquals("模型ID、API密钥和服务地址必须被提供或在.env文件中定义。", error.getMessage());
    }

    @Test
    void dotenvParsesCommonSyntax(@TempDir Path dir) throws IOException {
        Path file = dir.resolve(".env");
        Files.writeString(file, """
                # 注释行应被忽略
                LLM_MODEL_ID=deepseek-chat
                export LLM_API_KEY="sk-123"

                LLM_BASE_URL='https://api.deepseek.com/v1'
                LLM_TIMEOUT = 60
                # LLM_DISABLED=1
                """, StandardCharsets.UTF_8);

        Map<String, String> values = Dotenv.read(file);

        assertEquals("deepseek-chat", values.get("LLM_MODEL_ID"));
        assertEquals("sk-123", values.get("LLM_API_KEY"));
        assertEquals("https://api.deepseek.com/v1", values.get("LLM_BASE_URL"));
        assertEquals("60", values.get("LLM_TIMEOUT"));
        assertNull(values.get("LLM_DISABLED"), "注释掉的配置不应被加载");
    }

    @Test
    void dotenvReturnsEmptyMapWhenFileMissing(@TempDir Path dir) {
        assertTrue(Dotenv.read(dir.resolve("missing.env")).isEmpty());
    }

    /**
     * 真实调用 .env 里配置的模型，验证配置和网络是否可用。
     * 模型回复是不确定的，所以只校验「拿到了非空结果」，不要断言具体文案。
     */
    @Test
    void testChatToLlm() {
        String llmModelId = Dotenv.get("LLM_MODEL_ID");
        String llmApiKey = Dotenv.get("LLM_API_KEY");
        String llmBaseUrl = Dotenv.get("LLM_BASE_URL");

        Assumptions.assumeTrue(!isBlank(llmModelId) && !isBlank(llmApiKey) && !isBlank(llmBaseUrl),
                "未在 .env 中配置 LLM_* 时跳过真实调用");

        try (HelloAgentsLLM llm = new HelloAgentsLLM(llmModelId, llmApiKey, llmBaseUrl, 20)) {
            String reply = llm.think(List.of(
                    Map.of("role", "system", "content", "You are helpful."),
                    Map.of("role", "user", "content", "介绍一下你自己")
            ));

            assertNotNull(reply, "模型没有返回内容，检查 API 密钥和网络");
            assertFalse(reply.isBlank(), "模型返回了空内容");
        }
    }



    @Test
    void thinkWithSinglePrompt() throws IOException {
        startServer("/v1/chat/completions", sseHandler("pong"));

        try (HelloAgentsLLM llm = new HelloAgentsLLM("test-model", "sk-test", baseUrl(), 20)) {
            assertEquals("pong", llm.think("ping"));
        }
    }

    @Test
    void thinkWithMessageCollection() throws IOException {
        startServer("/v1/chat/completions", sseHandler("hello"));

        try (HelloAgentsLLM llm = new HelloAgentsLLM("test-model", "sk-test", baseUrl(), 20)) {
            List<Message> messages = List.of(
                    new Message("You are helpful.", MessageRole.SYSTEM),
                    new Message("Say hello", MessageRole.USER)
            );

            assertEquals("hello", llm.think(messages));
        }
    }

    /**
     * 构造一个客户端并在本地起一个最小服务后调用 think，用于消息参数校验的用例。
     */
    private void newInstanceAndThink(List<Map<String, String>> messages) {
        try (HelloAgentsLLM llm = new HelloAgentsLLM("test-model", "sk-test", "http://127.0.0.1:1/v1", 5)) {
            llm.think(messages);
        }
    }

    private void startServer(String path, HttpHandler handler) throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext(path, handler);
        server.start();
    }

    private String baseUrl() {
        return "http://127.0.0.1:" + server.getAddress().getPort() + "/v1";
    }

    private static HttpHandler sseHandler(String... parts) {
        return exchange -> {
            exchange.getResponseHeaders().add("Content-Type", "text/event-stream");
            exchange.sendResponseHeaders(200, 0);
            try (OutputStream out = exchange.getResponseBody()) {
                for (String part : parts) {
                    out.write(("data: " + chunkJson(part) + "\n\n").getBytes(StandardCharsets.UTF_8));
                }
                out.write("data: [DONE]\n\n".getBytes(StandardCharsets.UTF_8));
            }
        };
    }

    private static HttpHandler jsonHandler(int status, String body) {
        return exchange -> {
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, bytes.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(bytes);
            }
        };
    }

    private static String chunkJson(String content) {
        return "{\"id\":\"chatcmpl-test\",\"object\":\"chat.completion.chunk\",\"created\":1,"
                + "\"model\":\"test-model\",\"choices\":[{\"index\":0,"
                + "\"delta\":{\"content\":\"" + content + "\"},\"finish_reason\":null}]}";
    }

    private static boolean envMissing(String name) {
        return System.getenv(name) == null;
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
