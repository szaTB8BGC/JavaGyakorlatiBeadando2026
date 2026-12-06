
package com.example.gyakbeadando26.config;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class ApiSecurityConfig {

    @Bean
    @Order(1)
    public SecurityFilterChain apiSecurityFilterChain(
            HttpSecurity http,
            DaoAuthenticationProvider authenticationProvider)
            throws Exception {

        AuthenticationEntryPoint entryPoint =
                (request, response, exception) -> {

                    response.setStatus(
                            HttpServletResponse.SC_UNAUTHORIZED
                    );

                    response.setHeader(
                            "WWW-Authenticate",
                            "Basic realm=\"F1 Race Center API\", charset=\"UTF-8\""
                    );

                    response.setContentType("application/json");
                    response.setCharacterEncoding("UTF-8");

                    response.getWriter().write(
                            "{\"status\":401,\"error\":\"Unauthorized\"}"
                    );
                };

        http
                .securityMatcher("/api/**")

                .authenticationProvider(authenticationProvider)

                .authorizeHttpRequests(auth -> auth

                        .dispatcherTypeMatchers(
                                DispatcherType.ERROR
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/pilotak",
                                "/api/pilotak/**"
                        ).permitAll()

                        .requestMatchers(
                                "/api/pilotak",
                                "/api/pilotak/**"
                        ).hasRole("ADMIN")

                        .anyRequest().denyAll()
                )

                .httpBasic(basic -> basic
                        .authenticationEntryPoint(entryPoint)
                )

                .formLogin(form -> form.disable())

                .logout(logout -> logout.disable())

                .requestCache(cache -> cache.disable())

                .sessionManagement(session -> session
                        .sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .exceptionHandling(exception -> exception

                        .authenticationEntryPoint(entryPoint)

                        .accessDeniedHandler(
                                (request, response, denied) -> {

                                    response.setStatus(
                                            HttpServletResponse.SC_FORBIDDEN
                                    );

                                    response.setContentType(
                                            "application/json"
                                    );

                                    response.setCharacterEncoding("UTF-8");

                                    response.getWriter().write(
                                            "{\"status\":403,\"error\":\"Forbidden\"}"
                                    );
                                }
                        )
                )

                .csrf(csrf -> csrf.disable());

        return http.build();
    }
}
