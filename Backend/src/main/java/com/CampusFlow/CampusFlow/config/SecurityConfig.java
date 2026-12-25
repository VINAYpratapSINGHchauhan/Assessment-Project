package com.CampusFlow.CampusFlow.config;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.CampusFlow.CampusFlow.security.JwtFilter;
import com.CampusFlow.CampusFlow.security.JwtUtil;
import com.CampusFlow.CampusFlow.security.CustomUserDetailsService;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtFilter jwtFilter;

    public SecurityConfig(JwtUtil jwtUtil, CustomUserDetailsService userDetailsService) {
        this.jwtFilter = new JwtFilter(jwtUtil, userDetailsService);
    }

    @Value("${app.cors.origin}")
    private String frontendOrigin;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration)
            throws Exception {

        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .cors(cors ->
                cors.configurationSource(corsConfigurationSource()))

            .sessionManagement(session ->
                session.sessionCreationPolicy(
                        SessionCreationPolicy.STATELESS))

            .exceptionHandling(exception -> exception
                .authenticationEntryPoint((req, res, e) -> {
                    res.setStatus(401);
                    res.setContentType("application/json");
                    res.getWriter().write("{\"message\":\"Authentication required\"}");
                })
                .accessDeniedHandler((req, res, e) -> {
                    res.setStatus(403);
                    res.setContentType("application/json");
                    res.getWriter().write("{\"message\":\"Access denied\"}");
                }))

            .authorizeHttpRequests(auth -> auth

                .requestMatchers(
                    "/api/auth/login",
                    "/swagger-ui/**",
                    "/swagger-ui.html",
                    "/v3/api-docs/**"
                ).permitAll()

                .requestMatchers(HttpMethod.GET, "/api/auth/me").authenticated()
                .requestMatchers(HttpMethod.POST, "/api/auth/logout").authenticated()

                .requestMatchers("/api/dashboard/admin")
                    .hasRole("ADMIN")

                .requestMatchers("/api/dashboard/faculty")
                    .hasRole("FACULTY")

                .requestMatchers("/api/dashboard/student")
                    .hasRole("STUDENT")

                .requestMatchers(
                    "/api/users", "/api/users/**",
                    "/api/departments", "/api/departments/**"
                ).hasRole("ADMIN")

                .requestMatchers(HttpMethod.GET, "/api/courses/my-courses")
                    .hasAnyRole("FACULTY", "STUDENT")

                .requestMatchers("/api/courses", "/api/courses/**")
                    .hasRole("ADMIN")

                .requestMatchers(HttpMethod.GET,
                    "/api/enrollments/student/**")
                    .hasAnyRole("ADMIN", "STUDENT")

                .requestMatchers(HttpMethod.GET, "/api/enrollments")
                    .hasAnyRole("ADMIN", "FACULTY")

                .requestMatchers("/api/enrollments", "/api/enrollments/**")
                    .hasRole("ADMIN")

                .requestMatchers(HttpMethod.POST, "/api/attendance")
                    .hasRole("FACULTY")

                .requestMatchers(HttpMethod.GET, "/api/attendance/course/**")
                    .hasRole("FACULTY")

                .requestMatchers(HttpMethod.GET, "/api/attendance/**")
                    .hasRole("STUDENT")

                .requestMatchers(HttpMethod.GET,
                    "/api/assignments", "/api/assignments/**")
                    .hasAnyRole("FACULTY", "STUDENT")

                .requestMatchers("/api/assignments", "/api/assignments/**")
                    .hasRole("FACULTY")

                .requestMatchers(HttpMethod.POST, "/api/submissions")
                    .hasRole("STUDENT")

                .requestMatchers(HttpMethod.GET,
                    "/api/submissions/my-submissions")
                    .hasRole("STUDENT")

                .requestMatchers(HttpMethod.GET,
                    "/api/submissions/assignment/**")
                    .hasRole("FACULTY")

                .requestMatchers(HttpMethod.PATCH,
                    "/api/submissions/*/evaluate")
                    .hasRole("FACULTY")

                .requestMatchers(HttpMethod.GET, "/api/submissions/*")
                    .hasAnyRole("FACULTY", "STUDENT")

                .requestMatchers(HttpMethod.GET,
                    "/api/announcements", "/api/announcements/**")
                    .hasAnyRole("FACULTY", "STUDENT")

                .requestMatchers("/api/announcements",
                    "/api/announcements/**")
                    .hasRole("FACULTY")

                .anyRequest().denyAll()
            )

            .addFilterBefore(
                jwtFilter,
                UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(
                List.of(frontendOrigin));

        configuration.setAllowedMethods(
                List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));

        configuration.setAllowedHeaders(
                List.of("Authorization", "Content-Type"));

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}