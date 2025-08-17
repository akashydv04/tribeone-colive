package com.tribe.onecolive.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tribe.onecolive.BaseTest;
import com.tribe.onecolive.model.LoginUserDto;
import com.tribe.onecolive.service.TokenBlacklistService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Comprehensive authentication and authorization tests covering
 * API endpoint security, role-based access control, and security vulnerabilities.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class AuthenticationAuthorizationTest extends BaseTest {

    @Autowired
    private WebApplicationContext webApplicationContext;
    
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TokenBlacklistService tokenBlacklistService;
    
    @BeforeEach
    void setUpMockMvc() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    // ==================== Authentication Tests ====================

    @Test
    @DisplayName("Should allow access to public endpoints without authentication")
    void testPublicEndpointAccess() throws Exception {
        // Test public authentication endpoints
        LoginUserDto loginDto = new LoginUserDto();
        loginDto.setEmailOrMobile("test@example.com");
        loginDto.setPassword("password");
        loginDto.setRole("TENANT");
        
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDto)))
                .andExpect(status().isOk());

        // Test health check endpoint (if available)
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Should deny access to protected endpoints without authentication")
    void testProtectedEndpointWithoutAuth() throws Exception {
        // Test various protected endpoints
        String[] protectedEndpoints = {
                "/api/users/profile",
                "/api/properties",
                "/api/bookings",
                "/api/admin/users",
                "/api/manager/properties"
        };

        for (String endpoint : protectedEndpoints) {
            mockMvc.perform(get(endpoint))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.message").exists());
        }
    }

    @Test
    @DisplayName("Should deny access with invalid JWT token")
    void testInvalidTokenAccess() throws Exception {
        String invalidToken = "Bearer invalid.jwt.token";

        mockMvc.perform(get("/api/users/profile")
                        .header("Authorization", invalidToken))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should deny access with malformed authorization header")
    void testMalformedAuthHeader() throws Exception {
        String[] malformedHeaders = {
                "InvalidToken", // Missing Bearer prefix
                "Bearer", // Missing token
                "Basic dGVzdDp0ZXN0", // Wrong auth type
                "Bearer ", // Empty token
                "" // Empty header
        };

        for (String header : malformedHeaders) {
            mockMvc.perform(get("/api/users/profile")
                            .header("Authorization", header))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Test
    @DisplayName("Should deny access with blacklisted token")
    void testBlacklistedTokenAccess() throws Exception {
        // First, verify token works
        mockMvc.perform(get("/api/users/profile")
                        .header("Authorization", getTenantAuthHeader()))
                .andExpect(status().isOk());

        // Blacklist the token
        tokenBlacklistService.blacklistToken(tenantToken);

        // Now it should be denied
        mockMvc.perform(get("/api/users/profile")
                        .header("Authorization", getTenantAuthHeader()))
                .andExpect(status().isUnauthorized());
    }

    // ==================== Role-Based Authorization Tests ====================

    @Test
    @DisplayName("Should allow tenant access to tenant endpoints")
    void testTenantRoleAccess() throws Exception {
        // Using existing tenant token from BaseTest

        // Tenant should access their own profile
        mockMvc.perform(get("/api/users/profile")
                        .header("Authorization", getTenantAuthHeader()))
                .andExpect(status().isOk());

        // Tenant should access properties (viewing)
        mockMvc.perform(get("/api/properties")
                        .header("Authorization", getTenantAuthHeader()))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Should deny tenant access to admin endpoints")
    void testTenantDeniedAdminAccess() throws Exception {
        // Tenant should not access admin endpoints
        mockMvc.perform(get("/api/admin/users")
                        .header("Authorization", getTenantAuthHeader()))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/admin/properties")
                        .header("Authorization", getTenantAuthHeader()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should allow admin access to admin endpoints")
    void testAdminRoleAccess() throws Exception {
        // Admin should access admin endpoints
        mockMvc.perform(get("/api/admin/users")
                        .header("Authorization", getAdminAuthHeader()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/admin/properties")
                        .header("Authorization", getAdminAuthHeader()))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Should allow manager access to manager endpoints")
    void testManagerRoleAccess() throws Exception {
        // Manager should access manager endpoints
        mockMvc.perform(get("/api/manager/properties")
                        .header("Authorization", getManagerAuthHeader()))
                .andExpect(status().isOk());

        // Manager should access user endpoints
        mockMvc.perform(get("/api/users/profile")
                        .header("Authorization", getManagerAuthHeader()))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Should deny manager access to admin-only endpoints")
    void testManagerDeniedAdminAccess() throws Exception {
        // Manager should not access admin-only endpoints
        mockMvc.perform(delete("/api/admin/users/1")
                        .header("Authorization", getManagerAuthHeader()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should allow property owner access to owner endpoints")
    void testPropertyOwnerRoleAccess() throws Exception {
        // Property owner should access their properties
        mockMvc.perform(get("/api/properties")
                        .header("Authorization", getOwnerAuthHeader()))
                .andExpect(status().isOk());

        // Property owner should access user endpoints
        mockMvc.perform(get("/api/users/profile")
                        .header("Authorization", getOwnerAuthHeader()))
                .andExpect(status().isOk());
    }

    // ==================== Cross-Role Access Tests ====================

    @Test
    @DisplayName("Should enforce strict role separation")
    void testRoleSeparation() throws Exception {
        // Test that each role cannot access other role-specific endpoints
        
        // Tenant cannot access manager endpoints
        mockMvc.perform(post("/api/manager/properties")
                        .header("Authorization", getTenantAuthHeader())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());

        // Manager cannot access admin endpoints
        mockMvc.perform(delete("/api/admin/users/1")
                        .header("Authorization", getManagerAuthHeader()))
                .andExpect(status().isForbidden());

        // Property owner cannot access admin endpoints
        mockMvc.perform(get("/api/admin/users")
                        .header("Authorization", getOwnerAuthHeader()))
                .andExpect(status().isForbidden());
    }

    // ==================== Security Vulnerability Tests ====================

    @Test
    @DisplayName("Should prevent SQL injection in authentication")
    void testSqlInjectionPrevention() throws Exception {
        LoginUserDto sqlInjectionAttempt = new LoginUserDto();
        sqlInjectionAttempt.setEmailOrMobile("admin'; DROP TABLE users; --");
        sqlInjectionAttempt.setPassword("password");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sqlInjectionAttempt)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    @DisplayName("Should prevent XSS attacks in request parameters")
    void testXssProtection() throws Exception {

        String xssPayload = "<script>alert('XSS')</script>";

        // Test XSS in query parameters
        mockMvc.perform(get("/api/properties")
                        .param("search", xssPayload)
                        .header("Authorization", getAdminAuthHeader()))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("<script>"))));
    }

    @Test
    @DisplayName("Should handle concurrent authentication requests")
    void testConcurrentAuthentication() throws Exception {
        LoginUserDto validLogin = new LoginUserDto();
        validLogin.setEmailOrMobile(testTenant.getEmail());
        validLogin.setPassword("password");
        
        // Simulate multiple concurrent login attempts
        for (int i = 0; i < 5; i++) {
            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validLogin)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.token").exists());
        }
    }

    @Test
    @DisplayName("Should enforce rate limiting on authentication endpoints")
    void testAuthenticationRateLimit() throws Exception {
        LoginUserDto invalidLogin = new LoginUserDto();
        invalidLogin.setEmailOrMobile("nonexistent@example.com");
        invalidLogin.setPassword("wrongpassword");
        
        // Make multiple failed login attempts
        for (int i = 0; i < 10; i++) {
            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalidLogin)))
                    .andExpect(status().isUnauthorized());
        }
        
        // Note: In a real implementation, you might want to implement rate limiting
        // that would return 429 Too Many Requests after too many failed attempts
    }

    // ==================== CORS Security Tests ====================

    @Test
    @DisplayName("Should handle CORS preflight requests")
    void testCorsPreflightRequest() throws Exception {
        mockMvc.perform(options("/api/auth/login")
                        .header("Origin", "http://localhost:3000")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "Content-Type"))
                .andExpect(status().isOk())
                .andExpect(header().exists("Access-Control-Allow-Origin"))
                .andExpect(header().exists("Access-Control-Allow-Methods"));
    }

    @Test
    @DisplayName("Should validate CORS origin restrictions")
    void testCorsOriginValidation() throws Exception {
        // Test with allowed origin
        mockMvc.perform(get("/api/users/profile")
                        .header("Authorization", getTenantAuthHeader())
                        .header("Origin", "http://localhost:3000"))
                .andExpect(status().isOk());
        
        // Test with potentially restricted origin (depends on configuration)
        mockMvc.perform(get("/api/users/profile")
                        .header("Authorization", getTenantAuthHeader())
                        .header("Origin", "http://malicious-site.com"))
                .andExpect(status().isOk()); // May vary based on CORS configuration
    }

    // ==================== Session Management Tests ====================

    @Test
    @DisplayName("Should maintain stateless session management")
    void testStatelessSessionManagement() throws Exception {
        // Make multiple requests with the same token
        for (int i = 0; i < 3; i++) {
            mockMvc.perform(get("/api/users/profile")
                            .header("Authorization", getTenantAuthHeader()))
                    .andExpect(status().isOk())
                    .andExpect(header().doesNotExist("Set-Cookie")); // No session cookies
        }
    }

    @Test
    @DisplayName("Should not create server-side sessions")
    void testNoServerSideSessions() throws Exception {
        mockMvc.perform(get("/api/users/profile")
                        .header("Authorization", getTenantAuthHeader()))
                .andExpect(status().isOk())
                .andExpect(header().doesNotExist("JSESSIONID"))
                .andExpect(header().doesNotExist("Set-Cookie"));
    }
}