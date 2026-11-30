package com.learn.javacode.controller;

import com.learn.javacode.dto.ImportRequest;
import com.learn.javacode.service.ImportService;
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
    public Map<String, Object> importData(@RequestBody(required = false) ImportRequest req) {
        ImportRequest safe = req == null ? new ImportRequest(null, null, null, "replace") : req;
        return importService.importData(safe);
    }
}
