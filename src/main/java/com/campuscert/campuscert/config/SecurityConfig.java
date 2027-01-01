package com.campuscert.campuscert.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // 1. ADMIN ONLY: event management (checked first)
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/verify/*/revoke").hasRole("ADMIN")
                        .requestMatchers("/events/manage", "/events/new", "/events/*/edit").authenticated()
                        .requestMatchers(HttpMethod.POST, "/events", "/events/*/publish",
                                "/events/*/unpublish", "/events/*/delete").authenticated()

                        // 2. PUBLIC: pages anyone can view
                        .requestMatchers(HttpMethod.GET, "/", "/events", "/events/*", "/clubs", "/verify", "/verify/*").permitAll()
                        .requestMatchers("/signup", "/login", "/error", "/css/**", "/js/**", "/img/**").permitAll()

                        // 3. Everything else: must be logged in
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .usernameParameter("email")
                        .defaultSuccessUrl("/events", false)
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