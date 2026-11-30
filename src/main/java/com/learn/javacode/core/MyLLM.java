package com.learn.javacode.core;

import com.openai.client.okhttp.OpenAIOkHttpClient;

import java.time.Duration;

public class MyLLM extends HelloAgentsLLM {
    public MyLLM(String model, String apiKey, String baseUrl, Integer timeout, String provider) {
        super(model, apiKey, baseUrl, timeout, provider);
    }

    public MyLLM(String model, String apiKey, String baseUrl, Integer timeout) {
        super(model, apiKey, baseUrl, timeout);
    }
}
