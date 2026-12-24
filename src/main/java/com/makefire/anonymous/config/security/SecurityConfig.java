package com.makefire.anonymous.config.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;

/**
 *packageName : com.makefire.anonymous
 * fileName : SecurityConfig
 * author : 최푸름
 * date : 22-01-14
 * description : 시큐리티 설정 클래스
 * =================================
 * DATE     AUTHOR   NOTE
 * 22-01-15 최푸름
 * ---------------------------------
 */
@RequiredArgsConstructor
@EnableWebSecurity
@Configuration
@EnableMethodSecurity(
        securedEnabled = true, prePostEnabled = false
)
public class SecurityConfig {
    @Bean
    public WebSecurityCustomizer webSecurityCustomizer() {
        // Preserve the existing public routes, including those outside /v1.
        return web -> web.ignoring().requestMatchers("/**");
    }
}
