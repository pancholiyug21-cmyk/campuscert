package com.campuscert.campuscert.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // 1. Management pages: login required (checked FIRST)
                        .requestMatchers("/events/manage", "/events/new", "/events/*/edit").authenticated()
                        // 2. Public pages
                        .requestMatchers("/", "/events", "/signup", "/login", "/error", "/css/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/events/*").permitAll()
                        // 3. Everything else (POST create/publish/delete…): login required
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")                 // our own login page
                        .usernameParameter("email")          // the form field is called "email"
                        .defaultSuccessUrl("/events", false) // where to go after login
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}