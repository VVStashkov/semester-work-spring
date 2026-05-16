package ru.kpfu.itis.group400.stashkov.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/events/**").permitAll()   // разрешаем доступ к /events и /events/*
                        .anyRequest().denyAll()                     // остальное запрещаем (или .authenticated())
                )
                .csrf(csrf -> csrf.disable());                  // для тестов упрощаем
        return http.build();
    }
}