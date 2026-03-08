package com.example.demo.security;

import com.example.demo.utils.JwtFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class MySecurityConfig {

    private final JwtFilter jwtFilter;

    public MySecurityConfig(JwtFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth ->
                auth
                    .requestMatchers(
                        "/auth/signin",
                        "/auth/signup",
                        "/v3/api-docs", // <--- Importante: la ruta base
                        "/v3/api-docs/**", // Los sub-recursos
                        "/swagger-ui/**", // La interfaz
                        "/swagger-ui.html", // El punto de entrada
                        "/auth/**", // Tus rutas de login/registro
                        "/ws/**" // WebSocket endpoints
                    )
                    .permitAll()
                    .anyRequest()
                    .authenticated()
            )
            .addFilterBefore(
                jwtFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}
