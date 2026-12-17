package com.keshavnest.keshavnest.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/** Logs API request outcomes without logging request bodies or credentials. */
@Component
@Order(Ordered.LOWEST_PRECEDENCE)
public class ApiRequestLoggingFilter extends OncePerRequestFilter {
  private static final Logger log = LoggerFactory.getLogger(ApiRequestLoggingFilter.class);
  private static final String REQUEST_ID_HEADER = "X-Request-Id";
  private static final String REQUEST_ID_MDC_KEY = "requestId";

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    String requestId = requestId(request.getHeader(REQUEST_ID_HEADER));
    long startedAt = System.nanoTime();
    MDC.put(REQUEST_ID_MDC_KEY, requestId);
    response.setHeader(REQUEST_ID_HEADER, requestId);

    log.info(
        "api_request event=api_request requestId={} method={} path={}",
        requestId,
        request.getMethod(),
        request.getRequestURI());

    try {
      filterChain.doFilter(request, response);
      long durationMs = elapsedMs(startedAt);
      int status = response.getStatus();
      if (status >= 400) {
        log.warn(
            "api_failure event=api_failure requestId={} method={} path={} status={} durationMs={}",
            requestId,
            request.getMethod(),
            request.getRequestURI(),
            status,
            durationMs);
      } else {
        log.info(
            "api_success event=api_success requestId={} method={} path={} status={} durationMs={}",
            requestId,
            request.getMethod(),
            request.getRequestURI(),
            status,
            durationMs);
      }
    } catch (ServletException | IOException exception) {
      log.error(
          "api_exception event=api_exception requestId={} method={} path={} durationMs={} exceptionType={}",
          requestId,
          request.getMethod(),
          request.getRequestURI(),
          elapsedMs(startedAt),
          exception.getClass().getSimpleName());
      throw exception;
    } catch (RuntimeException exception) {
      log.error(
          "api_exception event=api_exception requestId={} method={} path={} durationMs={} exceptionType={}",
          requestId,
          request.getMethod(),
          request.getRequestURI(),
          elapsedMs(startedAt),
          exception.getClass().getSimpleName());
      throw exception;
    } finally {
      MDC.remove(REQUEST_ID_MDC_KEY);
    }
  }

  private static String requestId(String suppliedRequestId) {
    if (suppliedRequestId != null && suppliedRequestId.matches("[A-Za-z0-9._:-]{1,64}")) {
      return suppliedRequestId;
    }
    return UUID.randomUUID().toString();
  }

  private static long elapsedMs(long startedAt) {
    return (System.nanoTime() - startedAt) / 1_000_000;
  }
}
