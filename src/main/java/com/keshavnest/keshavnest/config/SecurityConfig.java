package com.keshavnest.keshavnest.config;

import com.keshavnest.keshavnest.filter.JwtAuthenticationFilter;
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
  private final Environment environment;

  public SecurityConfig(
      JwtAuthenticationFilter jwtAuthenticationFilter,
      AuthenticationProvider authenticationProvider,
      CustomAccessDeniedHandler customAccessDeniedHandler,
      Environment environment) {
    this.authenticationProvider = authenticationProvider;
    this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    this.customAccessDeniedHandler = customAccessDeniedHandler;
    this.environment = environment;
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
                    .access((authentication, context) ->
                        new org.springframework.security.authorization.AuthorizationDecision(
                            environment.acceptsProfiles(Profiles.of("dev", "test"))))
                    .requestMatchers(
                        HttpMethod.GET,
                        "/",
                        "/home",
                        "/index.html",
                        "/src/main/resources/templates/index.html",
                        "/src/main/resources/static/index.html")
                    .permitAll()
                    .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html")
                    .access((authentication, context) ->
                        new org.springframework.security.authorization.AuthorizationDecision(
                            environment.acceptsProfiles(Profiles.of("dev", "test", "uat"))))
                    .requestMatchers("/actuator/health", "/actuator/info")
                    .permitAll()
                    .requestMatchers("/actuator/**")
                    .hasRole("APP_ADMIN")
                    .requestMatchers("/api/admin/**")
                    .hasRole("APP_ADMIN")
                    .requestMatchers("/api/manager/**")
                    .hasRole("APP_MANAGER")
                    .requestMatchers("/api/owner/**")
                    .hasRole("PROPERTY_OWNER")
                    .requestMatchers(HttpMethod.GET, "/api/public/**", "/api/files/profiles/**")
                    .permitAll() // Allow public access to profile images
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
    String allowedOrigins = environment.getProperty("cors.allowed.origins", "");
    configuration.setAllowedOrigins(
        Arrays.stream(allowedOrigins.split(","))
            .map(String::trim)
            .filter(origin -> !origin.isBlank())
            .toList());
    configuration.setAllowedMethods(
        Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
    configuration.setAllowedHeaders(
        Arrays.asList("Authorization", "Content-Type", "X-Requested-With", "Accept", "Origin", "X-Request-Id"));
    configuration.setAllowCredentials(true);
    configuration.setMaxAge(3600L);

    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
  }
}
