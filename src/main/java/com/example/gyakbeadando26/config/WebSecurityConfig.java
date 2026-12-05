
package com.example.gyakbeadando26.config;

import com.example.gyakbeadando26.service.CustomUserDetailsService;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import jakarta.servlet.DispatcherType;

@Configuration
public class WebSecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    public WebSecurityConfig(
            CustomUserDetailsService userDetailsService) {

        this.userDetailsService = userDetailsService;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder());

        return provider;
    }

    @Bean
    public AuthenticationSuccessHandler authenticationSuccessHandler() {

        return (request, response, authentication) -> {

            boolean isAdmin = authentication
                    .getAuthorities()
                    .stream()
                    .anyMatch(authority ->
                            authority.getAuthority()
                                    .equals("ROLE_ADMIN"));

            if (isAdmin) {

                response.sendRedirect(
                        request.getContextPath() + "/admin"
                );

            } else {

                response.sendRedirect(
                        request.getContextPath() + "/user"
                );
            }
        };
    }

    @Bean
    @Order(2)
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .authenticationProvider(authenticationProvider())

                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()

                        .requestMatchers(
                                "/",
                                "/register",
                                "/login",
                                "/assets/**",
                                "/images/**",
                                "/css/**",
                                "/js/**",
                                "/adatbazis",
                                "/kapcsolat",
                                "/diagram",
                                "/rest"
                        ).permitAll()

                        .requestMatchers("/user")
                        .hasAnyRole("USER", "ADMIN")

                        .requestMatchers("/admin")
                        .hasRole("ADMIN")

                        .requestMatchers("/messages")
                        .authenticated()

                        .requestMatchers("/crud", "/crud/**")
                        .hasRole("ADMIN")

                        .anyRequest().authenticated()
                )

                .formLogin(form -> form

                        .loginPage("/login")

                        .successHandler(
                                authenticationSuccessHandler()
                        )

                        .permitAll()
                )

                .logout(logout -> logout

                        .logoutSuccessUrl("/")

                        .permitAll()
                )

                .exceptionHandling(exception -> exception

                        .defaultAuthenticationEntryPointFor(

                                (request, response, authException) ->
                                        response.sendRedirect(
                                                request.getContextPath() + "/login"
                                        ),

                                request ->
                                        request.getServletPath().equals("/user")
                        )

                        .defaultAuthenticationEntryPointFor(

                                (request, response, authException) ->
                                        response.sendRedirect(
                                                request.getContextPath() + "/"
                                        ),

                                request ->
                                        request.getServletPath().equals("/admin")
                        )

                        .accessDeniedHandler(

                                (request, response, accessDeniedException) ->
                                        response.sendRedirect(
                                                request.getContextPath() + "/"
                                        )
                        )
                );

        return http.build();
    }
}
