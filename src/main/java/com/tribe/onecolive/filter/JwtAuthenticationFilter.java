package com.tribe.onecolive.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import com.tribe.onecolive.service.JwtService;
import com.tribe.onecolive.service.TokenBlacklistService;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    private final TokenBlacklistService tokenBlacklistService;

    public JwtAuthenticationFilter(
        JwtService jwtService,
        UserDetailsService userDetailsService,
        HandlerExceptionResolver handlerExceptionResolver,
        TokenBlacklistService tokenBlacklistService
    ) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
        this.tokenBlacklistService = tokenBlacklistService;
    }

    @Override
    protected void doFilterInternal(
        @NonNull HttpServletRequest request,
        @NonNull HttpServletResponse response,
        @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        final String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            final String jwt = authHeader.substring(7);

            // Check if the token is blacklisted
            if (tokenBlacklistService.isTokenBlacklisted(jwt)) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json");
                response.getWriter().write("{\"message\": \"Token has been blacklisted.\"}");
                return;
            }

            final String userEmail = jwtService.extractUsername(jwt);
            System.err.println("JWT Filter - Extracted username: " + userEmail);
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            if (userEmail != null && authentication == null) {
                System.err.println("JWT Filter - Loading user details for: " + userEmail);
                UserDetails userDetails = this.userDetailsService.loadUserByUsername(userEmail);
                System.err.println("JWT Filter - Loaded user details: " + userDetails.getUsername() + ", authorities: " + userDetails.getAuthorities());

                if (jwtService.isTokenValid(jwt, userDetails)) {
                    System.err.println("JWT Filter - Token is valid, setting authentication");
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );

                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                    System.err.println("JWT Filter - Authentication set successfully");
                } else {
                    System.err.println("JWT Filter - Token validation failed");
                }
            }

            filterChain.doFilter(request, response);
        } catch (Exception exception) {
            System.err.println("JWT Filter - Exception occurred: " + exception.getClass().getSimpleName() + ": " + exception.getMessage());
            exception.printStackTrace();
            
            // Return 401 Unauthorized for JWT-related exceptions
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            
            String jsonResponse;
            if (exception.getMessage().contains("blacklisted")) {
                jsonResponse = "{\"message\": \"Token has been blacklisted\", \"details\": \"Your session has been invalidated. Please log in again.\", \"error_code\": \"TOKEN_BLACKLISTED\", \"status_code\": 401}";
            } else if (exception.getMessage().contains("expired")) {
                jsonResponse = "{\"message\": \"Session expired\", \"details\": \"Your session has expired. Please log in again.\", \"error_code\": \"TOKEN_EXPIRED\", \"status_code\": 401}";
            } else {
                jsonResponse = "{\"message\": \"Authentication failed\", \"details\": \"" + exception.getMessage() + "\", \"error_code\": \"AUTHENTICATION_FAILED\", \"status_code\": 401}";
            }
            
            response.getWriter().write(jsonResponse);
            return;
        }
    }
}
