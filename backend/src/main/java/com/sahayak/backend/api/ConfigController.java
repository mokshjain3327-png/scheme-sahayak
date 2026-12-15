package com.sahayak.backend.api;

import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ConfigController {

    private final boolean aiEnabled;
    private final boolean ocrEnabled;

    public ConfigController(@Value("${app.ai.enabled}") boolean aiEnabled,
                            @Value("${app.ocr.enabled}") boolean ocrEnabled) {
        this.aiEnabled = aiEnabled;
        this.ocrEnabled = ocrEnabled;
    }

    @GetMapping("/config")
    public Map<String, Boolean> config() {
        return Map.of("ai_enabled", aiEnabled, "ocr_enabled", ocrEnabled);
    }
}