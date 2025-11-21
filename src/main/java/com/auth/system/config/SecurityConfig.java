package com.auth.system.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Deshabilitar la seguridad para todas las rutas (solo para desarrollo)
            .authorizeHttpRequests(authz -> authz
                .anyRequest().permitAll()
            )
            // Deshabilitar CSRF para desarrollo
            .csrf(csrf -> csrf.disable())
            // Deshabilitar frame options para H2 console
            .headers(headers -> headers
                .frameOptions().disable()
            );

        return http.build();
    }
}