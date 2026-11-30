package com.learn.javacode.core;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 极简 .env 读取工具。
 * 从进程工作目录下的 .env 文件加载 KEY=VALUE，支持空行、# 注释、export 前缀和单双引号包裹的值。
 */
final class Dotenv {

    private static final String FILE_NAME = ".env";

    private static volatile Map<String, String> cached;

    private Dotenv() {
    }

    /**
     * 读取 .env 中的配置项，不存在时返回 null。
     */
    static String get(String name) {
        return values().get(name);
    }

    private static Map<String, String> values() {
        Map<String, String> result = cached;
        if (result == null) {
            synchronized (Dotenv.class) {
                result = cached;
                if (result == null) {
                    result = read(Path.of(FILE_NAME));
                    cached = result;
                }
            }
        }
        return result;
    }

    /**
     * 解析 .env 文件；文件不存在或读取失败时返回空 Map。
     */
    static Map<String, String> read(Path file) {
        Map<String, String> values = new HashMap<>();
        if (!Files.isReadable(file)) {
            return values;
        }

        List<String> lines;
        try {
            lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.printf("⚠️ 读取 %s 失败: %s%n", file, e.getMessage());
            return values;
        }

        for (String raw : lines) {
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            if (line.startsWith("export ")) {
                line = line.substring("export ".length()).trim();
            }
            int index = line.indexOf('=');
            if (index <= 0) {
                continue;
            }
            String key = line.substring(0, index).trim();
            String value = line.substring(index + 1).trim();
            if (value.length() >= 2) {
                boolean quoted = (value.startsWith("\"") && value.endsWith("\""))
                        || (value.startsWith("'") && value.endsWith("'"));
                if (quoted) {
                    value = value.substring(1, value.length() - 1);
                }
            }
            if (!key.isEmpty()) {
                values.put(key, value);
            }
        }
        return values;
    }
}
