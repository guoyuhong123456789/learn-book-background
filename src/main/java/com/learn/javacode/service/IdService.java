package com.learn.javacode.service;

import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class IdService {
    public String newId(String prefix) {
        String rand = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        return prefix + "_" + Long.toString(System.currentTimeMillis(), 36) + "_" + rand;
    }
}
