package com.inventory.userservice.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Security Configuration for JWT-based authentication and authorization.
 * Configures Spring Security with JWT filters, CORS, CSRF protection, and role-based access control.
 */
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(
    prePostEnabled = true,
    securedEnabled = true,
    jsr250Enabled = true
)
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Autowired
    private UserDetailsService userDetailsService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(userDetailsService)
            .passwordEncoder(passwordEncoder());
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            // Disable CSRF for JWT-based authentication
            .csrf().disable()
            
            // Configure CORS
            .cors().configurationSource(corsConfigurationSource())
            .and()
            
            // Configure session management
            .sessionManagement()
            .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and()
            
            // Configure authorization rules
            .authorizeRequests()
            
            // Public endpoints
            .antMatchers("/api/v1/auth/**").permitAll()
            .antMatchers("/api/v1/health/**").permitAll()
            .antMatchers("/actuator/**").permitAll()
            .antMatchers("/swagger-ui/**").permitAll()
            .antMatchers("/v3/api-docs/**").permitAll()
            .antMatchers("/error").permitAll()
            
            // Health check endpoints
            .antMatchers("/health", "/health/**").permitAll()
            .antMatchers("/info", "/info/**").permitAll()
            
            // Admin-only endpoints
            .antMatchers("/api/v1/users/admin/**").hasRole("ADMIN")
            .antMatchers("/api/v1/users/system/**").hasRole("ADMIN")
            
            // Manager and Admin endpoints
            .antMatchers("/api/v1/users/management/**").hasAnyRole("ADMIN", "MANAGER")
            
            // User management endpoints
            .antMatchers("/api/v1/users/**").hasAnyRole("ADMIN", "MANAGER", "USER")
            
            // Default authentication required for all other endpoints
            .anyRequest().authenticated()
            .and()
            
            // Add JWT filter
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
            
            // Configure exception handling
            .exceptionHandling()
            .authenticationEntryPoint((request, response, authException) -> {
                response.setStatus(401);
                response.setContentType("application/json");
                response.getWriter().write("{\"success\":false,\"message\":\"Authentication required\"}");
            })
            .accessDeniedHandler((request, response, accessDeniedException) -> {
                response.setStatus(403);
                response.setContentType("application/json");
                response.getWriter().write("{\"success\":false,\"message\":\"Access denied\"}");
            });
    }

    /**
     * Configure CORS settings
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        // Allow all origins for development (restrict in production)
        configuration.setAllowedOriginPatterns(List.of("*"));
        
        // Allow common HTTP methods
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        
        // Allow common headers
        configuration.setAllowedHeaders(Arrays.asList(
            "Authorization",
            "Content-Type",
            "X-Requested-With",
            "Accept",
            "Origin",
            "Access-Control-Request-Method",
            "Access-Control-Request-Headers"
        ));
        
        // Allow credentials
        configuration.setAllowCredentials(true);
        
        // Set max age for preflight requests
        configuration.setMaxAge(3600L);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        
        return source;
    }

    /**
     * Configure security headers
     */
    @Bean
    public org.springframework.security.web.header.HeaderWriterFilter headerWriterFilter() {
        return new org.springframework.security.web.header.HeaderWriterFilter(
            Arrays.asList(
                new org.springframework.security.web.header.writers.StaticHeadersWriter(
                    "X-Content-Type-Options", "nosniff"
                ),
                new org.springframework.security.web.header.writers.StaticHeadersWriter(
                    "X-Frame-Options", "DENY"
                ),
                new org.springframework.security.web.header.writers.StaticHeadersWriter(
                    "X-XSS-Protection", "1; mode=block"
                ),
                new org.springframework.security.web.header.writers.StaticHeadersWriter(
                    "Referrer-Policy", "strict-origin-when-cross-origin"
                ),
                new org.springframework.security.web.header.writers.StaticHeadersWriter(
                    "Cache-Control", "no-cache, no-store, max-age=0, must-revalidate"
                ),
                new org.springframework.security.web.header.writers.StaticHeadersWriter(
                    "Pragma", "no-cache"
                ),
                new org.springframework.security.web.header.writers.StaticHeadersWriter(
                    "Expires", "0"
                )
            )
        );
    }

    /**
     * Configure password encoder with custom settings
     */
    @Bean
    public BCryptPasswordEncoder bCryptPasswordEncoder() {
        return new BCryptPasswordEncoder(12); // Strength of 12 for better security
    }

    /**
     * Configure authentication manager with custom settings
     */
    @Bean
    public AuthenticationManager authenticationManager(HttpSecurity http) throws Exception {
        return http.getSharedObject(AuthenticationManagerBuilder.class)
                .userDetailsService(userDetailsService)
                .passwordEncoder(passwordEncoder())
                .and()
                .build();
    }
} 