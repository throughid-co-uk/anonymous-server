package com.makefire.anonymous.config.web;

import java.util.Map;

import org.springframework.boot.EnvironmentPostProcessor;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.context.config.ConfigDataEnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

/** Translates the retired MVC matching option and supplies the existing JSON defaults. */
public class WebCompatibilityEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {
    @Override
    public int getOrder() {
        return ConfigDataEnvironmentPostProcessor.ORDER + 1;
    }

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        String matchingStrategy = "spring.mvc.pathmatch.matching-strategy";
        if ("ant_path_matcher".equals(environment.getProperty(matchingStrategy))) {
            environment.getPropertySources().addFirst(new MapPropertySource("legacyMvcMatchingStrategy",
                    Map.of(matchingStrategy, "path_pattern_parser")));
        }
        environment.getPropertySources().addLast(new MapPropertySource("anonymousJsonDefaults", Map.of(
                "spring.jackson.use-jackson2-defaults", true,
                "spring.jackson.serialization.indent-output", false,
                "spring.jackson.deserialization.fail-on-null-for-primitives", false,
                "spring.jackson.deserialization.fail-on-trailing-tokens", false)));
    }
}
