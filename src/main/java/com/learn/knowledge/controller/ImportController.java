package com.learn.knowledge.controller;

import com.learn.knowledge.dto.ImportRequest;
import com.learn.knowledge.service.ImportService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/import")
public class ImportController {

    private final ImportService importService;

    public ImportController(ImportService importService) {
        this.importService = importService;
    }

    @PostMapping
    public Map<String, Object> importAll(@RequestBody ImportRequest request) {
        int imported = importService.importAll(request);
        return Map.of("imported", imported, "mode", request.modeOrDefault());
    }
}
