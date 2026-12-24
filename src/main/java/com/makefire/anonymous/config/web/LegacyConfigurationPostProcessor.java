package com.makefire.anonymous.config.web;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.boot.EnvironmentPostProcessor;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.context.config.ConfigDataEnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

/** Adapts configuration values that the upgraded framework no longer accepts. */
public final class LegacyConfigurationPostProcessor implements EnvironmentPostProcessor, Ordered {

    @Override
    public int getOrder() {
        return ConfigDataEnvironmentPostProcessor.ORDER + 1;
    }

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        Map<String, Object> replacements = new LinkedHashMap<>();
        String matchingStrategy = "spring.mvc.pathmatch.matching-strategy";
        String strategy = environment.getProperty(matchingStrategy, "");
        if ("ant-path-matcher".equalsIgnoreCase(strategy.replace('_', '-'))) {
            replacements.put(matchingStrategy, "path-pattern-parser");
        }
        String dialect = "spring.jpa.properties.hibernate.dialect";
        if ("org.hibernate.dialect.MySQL5Dialect".equals(environment.getProperty(dialect))) {
            replacements.put(dialect, "org.hibernate.dialect.MySQLDialect");
        }
        String jdbcUrl = "spring.datasource.hikari.jdbc-url";
        String url = environment.getProperty(jdbcUrl);
        if ("jdbc:h2:mem:testdb;MODE=MYSQL".equals(url)) {
            // The schema uses the unquoted table name USER, a keyword in current H2.
            replacements.put(jdbcUrl, url + ";NON_KEYWORDS=USER");
        }
        if (!replacements.isEmpty()) {
            environment.getPropertySources().addFirst(new MapPropertySource("legacyFrameworkSettings", replacements));
        }

        // Apply the application's Jackson defaults even when a profile supplies its own application.yml.
        environment.getPropertySources().addLast(new MapPropertySource("jacksonCompatibilityDefaults", Map.of(
                "spring.jackson.use-jackson2-defaults", true,
                "spring.jackson.deserialization.fail-on-null-for-primitives", false,
                "spring.jackson.deserialization.fail-on-trailing-tokens", false,
                "spring.jackson.datatype.datetime.write-durations-as-timestamps", false)));
    }
}
