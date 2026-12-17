package com.keshavnest.keshavnest.filter;

import com.keshavnest.keshavnest.service.JwtService;
import com.keshavnest.keshavnest.service.TokenBlacklistService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
  private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

  private final JwtService jwtService;
  private final UserDetailsService userDetailsService;
  private final TokenBlacklistService tokenBlacklistService;

  public JwtAuthenticationFilter(
      JwtService jwtService,
      UserDetailsService userDetailsService,
      HandlerExceptionResolver handlerExceptionResolver,
      TokenBlacklistService tokenBlacklistService) {
    this.jwtService = jwtService;
    this.userDetailsService = userDetailsService;
    this.tokenBlacklistService = tokenBlacklistService;
  }

  @Override
  protected void doFilterInternal(
      @NonNull HttpServletRequest request,
      @NonNull HttpServletResponse response,
      @NonNull FilterChain filterChain)
      throws ServletException, IOException {
    final String authHeader = request.getHeader("Authorization");

    if (authHeader == null || !authHeader.startsWith("Bearer ")) {
      filterChain.doFilter(request, response);
      return;
    }

    try {
      final String jwt = authHeader.substring(7);

      if (tokenBlacklistService.isTokenBlacklisted(jwt)) {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.getWriter().write("{\"message\": \"Token has been blacklisted.\"}");
        return;
      }

      final String userEmail = jwtService.extractUsername(jwt);
      Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

      if (userEmail != null && authentication == null) {
        UserDetails userDetails = this.userDetailsService.loadUserByUsername(userEmail);

        if (jwtService.isTokenValid(jwt, userDetails)) {
          UsernamePasswordAuthenticationToken authToken =
              new UsernamePasswordAuthenticationToken(
                  userDetails, null, userDetails.getAuthorities());
          authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
          SecurityContextHolder.getContext().setAuthentication(authToken);
        } else {
          log.warn(
              "api_failure event=api_failure path={} status=401 errorCode=INVALID_TOKEN",
              request.getRequestURI());
        }
      }

      filterChain.doFilter(request, response);
    } catch (Exception exception) {
      log.warn(
          "api_exception event=api_exception path={} status=401 exceptionType={} exceptionMessage={}",
          request.getRequestURI(),
          exception.getClass().getSimpleName(),
          exception.getMessage());

      response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
      response.setContentType("application/json");

      String exceptionMessage = exception.getMessage() == null ? "" : exception.getMessage();
      String jsonResponse;
      if (exceptionMessage.contains("blacklisted")) {
        jsonResponse =
            "{\"message\": \"Token has been blacklisted\", \"details\": \"Your session has been invalidated. Please log in again.\", \"error_code\": \"TOKEN_BLACKLISTED\", \"status_code\": 401}";
      } else if (exceptionMessage.contains("expired")) {
        jsonResponse =
            "{\"message\": \"Session expired\", \"details\": \"Your session has expired. Please log in again.\", \"error_code\": \"TOKEN_EXPIRED\", \"status_code\": 401}";
      } else {
        jsonResponse =
            "{\"message\": \"Authentication failed\", \"details\": \"Authentication failed\", \"error_code\": \"AUTHENTICATION_FAILED\", \"status_code\": 401}";
      }

      response.getWriter().write(jsonResponse);
    }
  }
}
