package com.makefire.anonymous.config.swagger;

import io.swagger.v3.oas.annotations.Hidden;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Discovery endpoints for clients that used the previous Swagger integration. */
@Hidden
@RestController
public class LegacySwaggerController {
    @GetMapping("/swagger-resources")
    public List<Resource> swaggerResources() {
        return List.of(new Resource("default", "/v3/api-docs", "3.0.3", "/v3/api-docs"));
    }

    @GetMapping("/swagger-resources/configuration/security")
    public Map<String, Object> securityConfiguration() {
        return Map.of();
    }

    @GetMapping("/swagger-resources/configuration/ui")
    public Map<String, Object> uiConfiguration() {
        return Map.ofEntries(
                Map.entry("deepLinking", true),
                Map.entry("displayOperationId", false),
                Map.entry("defaultModelsExpandDepth", 1),
                Map.entry("defaultModelExpandDepth", 1),
                Map.entry("defaultModelRendering", "example"),
                Map.entry("displayRequestDuration", false),
                Map.entry("docExpansion", "none"),
                Map.entry("filter", false),
                Map.entry("operationsSorter", "alpha"),
                Map.entry("showExtensions", false),
                Map.entry("showCommonExtensions", false),
                Map.entry("tagsSorter", "alpha"),
                Map.entry("supportedSubmitMethods", List.of("get", "put", "post", "delete", "options", "head", "patch", "trace")));
    }

    @GetMapping("/v2/api-docs")
    public ResponseEntity<Void> unsupportedSwaggerVersion() {
        return ResponseEntity.notFound().build();
    }

    public record Resource(String name, String url, String swaggerVersion, String location) { }
}
