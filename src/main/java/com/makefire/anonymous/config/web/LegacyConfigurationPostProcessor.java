package com.makefire.anonymous.config.web;

import java.util.LinkedHashMap;
import java.util.Map;

import org.hibernate.dialect.MySQLDialect;
import org.springframework.boot.EnvironmentPostProcessor;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.context.config.ConfigDataEnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

/** Translates configuration values removed by the Spring Boot and Hibernate upgrades. */
public class LegacyConfigurationPostProcessor implements EnvironmentPostProcessor, Ordered {
    @Override
    public int getOrder() {
        return ConfigDataEnvironmentPostProcessor.ORDER + 1;
    }

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        Map<String, Object> replacements = new LinkedHashMap<>();
        String matcher = "spring.mvc.pathmatch.matching-strategy";
        if ("ant_path_matcher".equalsIgnoreCase(environment.getProperty(matcher))) {
            replacements.put(matcher, "path_pattern_parser");
        }
        String dialect = "spring.jpa.properties.hibernate.dialect";
        if ("org.hibernate.dialect.MySQL5Dialect".equals(environment.getProperty(dialect))) {
            replacements.put(dialect, MySQLDialect.class.getName());
        }
        if (!replacements.isEmpty()) {
            environment.getPropertySources().addFirst(new MapPropertySource("legacyConfigurationValues", replacements));
        }
    }
}
