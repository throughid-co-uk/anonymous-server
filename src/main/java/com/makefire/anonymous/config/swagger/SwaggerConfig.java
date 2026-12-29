package com.makefire.anonymous.config.swagger;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

/**
 *packageName : com.makefire.anonymous
 * fileName : SwaggerConfig
 * author : 최푸름
 * date : 22-01-14
 * description : 스웨거 설정 클래스
 * =================================
 * DATE     AUTHOR   NOTE
 * 22-01-15 최푸름
 * ---------------------------------
 */
@Configuration
@PropertySource("classpath:swagger.properties")
public class SwaggerConfig {

    @Bean
    public OpenAPI api() {
        return new OpenAPI().info(apiInfo());
    }

    /** Keeps the Springfox discovery URLs usable by existing documentation clients. */
    @RestController
    static class LegacySwaggerResources {
        private final String apiDocsPath;

        LegacySwaggerResources(@Value("${springdoc.api-docs.path:/v3/api-docs}") String apiDocsPath) {
            this.apiDocsPath = apiDocsPath;
        }

        @GetMapping("/swagger-resources")
        public List<Map<String, String>> resources() {
            return List.of(Map.of("name", "default", "url", apiDocsPath,
                    "swaggerVersion", "3.0.3", "location", apiDocsPath));
        }

        @GetMapping("/swagger-resources/configuration/security")
        public Map<String, Object> securityConfiguration() {
            return Map.of();
        }

        @GetMapping("/swagger-resources/configuration/ui")
        public Map<String, Object> uiConfiguration() {
            return Map.of("deepLinking", true, "docExpansion", "none", "operationsSorter", "alpha");
        }

        @GetMapping("/v2/api-docs")
        public ResponseEntity<Void> swaggerV2() {
            // The legacy Docket only published OpenAPI 3, not Swagger 2.
            return ResponseEntity.notFound().build();
        }
    }

    private Info apiInfo() {
        return new Info()
                .title("Anonymous API")
                .description("side toy project")
                .version("1.0");
    }
}