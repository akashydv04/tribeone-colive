package com.tribe.onecolive.config;

import com.tribe.onecolive.filter.JwtAuthenticationFilter;
import java.util.Arrays;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

  private final AuthenticationProvider authenticationProvider;
  private final JwtAuthenticationFilter jwtAuthenticationFilter;
  private final CustomAccessDeniedHandler customAccessDeniedHandler;

  public SecurityConfig(
      JwtAuthenticationFilter jwtAuthenticationFilter,
      AuthenticationProvider authenticationProvider,
      CustomAccessDeniedHandler customAccessDeniedHandler) {
    this.authenticationProvider = authenticationProvider;
    this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    this.customAccessDeniedHandler = customAccessDeniedHandler;
  }

  @Bean
  SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http.cors(cors -> cors.configurationSource(corsConfigurationSource())) // Configure CORS
        .csrf(csrf -> csrf.disable()) // Disable CSRF for JWT
        .authorizeHttpRequests(
            requests ->
                requests
                    .requestMatchers("/api/auth/**")
                    .permitAll()
                    .requestMatchers("/upload", "/upload/**")
                    .permitAll()
                    .requestMatchers(
                        HttpMethod.GET,
                        "/home",
                        "/index.html",
                        "/src/main/resources/templates/index.html",
                        "/src/main/resources/static/index.html")
                    .permitAll()
                    .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html")
                    .permitAll()
                    .requestMatchers("/actuator/**")
                    .permitAll()
                    .requestMatchers("/api/admin/**")
                    .hasRole("APP_ADMIN")
                    .requestMatchers("/api/manager/**")
                    .hasRole("APP_MANAGER")
                    .requestMatchers("/api/owner/**")
                    .hasRole("PROPERTY_OWNER")
                    .requestMatchers(
                        HttpMethod.GET,
                        "/api/public/**",
                        "/api/files/profiles/**",
                        "/api/files/properties/**",
                        "/api/files/tenants/**")
                    .permitAll() // Allow public GET access to public endpoints and stored image BLOBs
                    .anyRequest()
                    .authenticated())
        .sessionManagement(
            management ->
                management.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS)) // Ensure stateless session management
        .authenticationProvider(authenticationProvider) // Add authentication provider
        .addFilterBefore(
            jwtAuthenticationFilter,
            UsernamePasswordAuthenticationFilter
                .class) // Add JWT filter before UsernamePasswordAuthenticationFilter
        .exceptionHandling(
            exceptions ->
                exceptions.accessDeniedHandler(
                    customAccessDeniedHandler)); // Add custom access denied handler
    return http.build();
  }

  @Bean
  CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();

    // Get allowed origins from environment variable, fallback to localhost for development
    String allowedOrigins = System.getenv("CORS_ALLOWED_ORIGINS");
    if (allowedOrigins != null && !allowedOrigins.isEmpty()) {
      configuration.setAllowedOrigins(Arrays.asList(allowedOrigins.split(",")));
    } else {
      // Default development origins
      configuration.setAllowedOrigins(
          Arrays.asList("http://localhost:3000", "http://localhost:8080"));
    }

    configuration.setAllowedMethods(
        Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
    configuration.setAllowedHeaders(Arrays.asList("*")); // Allow all headers for flexibility
    configuration.setAllowCredentials(true);
    configuration.setMaxAge(3600L); // Cache preflight response for 1 hour

    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
  }
}
