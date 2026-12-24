package com.makefire.anonymous.config.swagger;

import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Keeps the former Swagger discovery URLs available to existing clients. */
@RestController
@ConditionalOnProperty(name = "springdoc.api-docs.enabled", matchIfMissing = true)
public class LegacySwaggerController {

    private final String apiDocsPath;

    public LegacySwaggerController(@Value("${springdoc.api-docs.path:/v3/api-docs}") String apiDocsPath) {
        this.apiDocsPath = apiDocsPath;
    }

    @GetMapping(value = "/swagger-resources", produces = "application/json")
    public List<Map<String, String>> resources(HttpServletRequest request) {
        String url = request.getContextPath() + apiDocsPath;
        return List.of(Map.of("name", "default", "url", url, "location", url, "swaggerVersion", "3.0.3"));
    }

    @GetMapping(value = "/swagger-resources/configuration/security", produces = "application/json")
    public Map<String, Object> securityConfiguration() {
        return Map.of();
    }

    @GetMapping(value = "/swagger-resources/configuration/ui", produces = "application/json")
    public Map<String, Object> uiConfiguration() {
        return Map.ofEntries(
                Map.entry("deepLinking", true), Map.entry("displayOperationId", false),
                Map.entry("defaultModelsExpandDepth", 1), Map.entry("defaultModelExpandDepth", 1),
                Map.entry("defaultModelRendering", "example"), Map.entry("displayRequestDuration", false),
                Map.entry("docExpansion", "none"), Map.entry("filter", false),
                Map.entry("operationsSorter", "alpha"), Map.entry("tagsSorter", "alpha"),
                Map.entry("showExtensions", false), Map.entry("showCommonExtensions", false));
    }

    @GetMapping("/v2/api-docs")
    public ResponseEntity<Void> legacyApiDocs(HttpServletRequest request) {
        return ResponseEntity.status(308).header("Location", request.getContextPath() + apiDocsPath).build();
    }
}
