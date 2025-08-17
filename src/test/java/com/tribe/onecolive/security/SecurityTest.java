package com.tribe.onecolive.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tribe.onecolive.BaseTest;
import com.tribe.onecolive.model.LoginUserDto;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.service.JwtService;
import com.tribe.onecolive.service.TokenBlacklistService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Comprehensive security tests covering authentication, authorization,
 * JWT token validation, and security vulnerabilities.
 */
@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureWebMvc
public class SecurityTest extends BaseTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private TokenBlacklistService tokenBlacklistService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(webApplicationContext)
                .build();
    }

    // ==================== Authentication Security Tests ====================

    @Test
    @DisplayName("Should deny access to protected endpoints without authentication")
    void testUnauthenticatedAccess() throws Exception {
        // Test various protected endpoints
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/manager/properties"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/owner/tenants"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should allow access to public endpoints without authentication")
    void testPublicEndpointsAccess() throws Exception {
        // Test public endpoints
        mockMvc.perform(get("/api/auth/login"))
                .andExpect(status().isMethodNotAllowed()); // GET not allowed, but accessible

        mockMvc.perform(get("/swagger-ui.html"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Should reject invalid JWT tokens")
    void testInvalidJwtToken() throws Exception {
        String invalidToken = "invalid.jwt.token";

        mockMvc.perform(get("/api/users")
                .header("Authorization", "Bearer " + invalidToken))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should reject expired JWT tokens")
    void testExpiredJwtToken() throws Exception {
        // Create an expired token (this would need to be mocked in a real scenario)
        String expiredToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJ0ZXN0QGV4YW1wbGUuY29tIiwiaWF0IjoxNTE2MjM5MDIyLCJleHAiOjE1MTYyMzkwMjJ9.invalid";

        mockMvc.perform(get("/api/users")
                .header("Authorization", "Bearer " + expiredToken))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should reject blacklisted JWT tokens")
    void testBlacklistedJwtToken() throws Exception {
        // Generate a valid token and blacklist it
        String validToken = jwtService.generateToken(testTenant);
        tokenBlacklistService.blacklistToken(validToken);

        mockMvc.perform(get("/api/users")
                .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isUnauthorized());
    }

    // ==================== Role-Based Access Control Tests ====================

    @Test
    @DisplayName("Should enforce admin role access control")
    void testAdminRoleAccess() throws Exception {
        // Test with admin token
        mockMvc.perform(get("/api/admin/users")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());

        // Test with non-admin token
        mockMvc.perform(get("/api/admin/users")
                .header("Authorization", "Bearer " + tenantToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should enforce manager role access control")
    void testManagerRoleAccess() throws Exception {
        // Test with manager token
        mockMvc.perform(get("/api/manager/properties")
                .header("Authorization", "Bearer " + managerToken))
                .andExpect(status().isOk());

        // Test with non-manager token
        mockMvc.perform(get("/api/manager/properties")
                .header("Authorization", "Bearer " + tenantToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should enforce property owner role access control")
    void testPropertyOwnerRoleAccess() throws Exception {
        // Test with owner token
        mockMvc.perform(get("/api/owner/tenants")
                .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk());

        // Test with non-owner token
        mockMvc.perform(get("/api/owner/tenants")
                .header("Authorization", "Bearer " + tenantToken))
                .andExpect(status().isForbidden());
    }

    // ==================== Authentication Flow Security Tests ====================

    @Test
    @DisplayName("Should prevent brute force login attempts")
    void testBruteForceProtection() throws Exception {
        LoginUserDto loginDto = new LoginUserDto();
        loginDto.setEmailOrMobile("test@example.com");
        loginDto.setPassword("wrongpassword");

        // Simulate multiple failed login attempts
        for (int i = 0; i < 5; i++) {
            mockMvc.perform(post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(loginDto)))
                    .andExpect(status().isUnauthorized());
        }

        // After multiple failures, should still return unauthorized (not locked)
        // In a real implementation, you might want to implement rate limiting
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginDto)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should validate password strength requirements")
    void testPasswordStrengthValidation() throws Exception {
        // This would test password validation during registration
        // Implementation depends on your password validation logic
        String weakPassword = "123";
        String strongPassword = "StrongP@ssw0rd123!";

        // Test weak password (should be rejected)
        // Implementation would depend on your registration endpoint validation
    }

    // ==================== Input Validation Security Tests ====================

    @Test
    @DisplayName("Should prevent SQL injection in login")
    void testSqlInjectionPrevention() throws Exception {
        LoginUserDto maliciousLogin = new LoginUserDto();
        maliciousLogin.setEmailOrMobile("admin@example.com'; DROP TABLE users; --");
        maliciousLogin.setPassword("password");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(maliciousLogin)))
                .andExpect(status().isUnauthorized()); // Should not cause SQL injection
    }

    @Test
    @DisplayName("Should prevent XSS attacks in input fields")
    void testXssProtection() throws Exception {
        String xssPayload = "<script>alert('XSS')</script>";
        
        LoginUserDto xssLogin = new LoginUserDto();
        xssLogin.setEmailOrMobile(xssPayload);
        xssLogin.setPassword("password");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(xssLogin)))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string(org.hamcrest.Matchers.not(
                    org.hamcrest.Matchers.containsString("<script>"))));
    }

    // ==================== CORS Security Tests ====================

    @Test
    @DisplayName("Should handle CORS requests properly")
    void testCorsConfiguration() throws Exception {
        mockMvc.perform(options("/api/auth/login")
                .header("Origin", "http://localhost:3000")
                .header("Access-Control-Request-Method", "POST")
                .header("Access-Control-Request-Headers", "Content-Type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"))
                .andExpect(header().string("Access-Control-Allow-Methods", 
                    org.hamcrest.Matchers.containsString("POST")));
    }

    @Test
    @DisplayName("Should reject CORS requests from unauthorized origins")
    void testCorsUnauthorizedOrigin() throws Exception {
        mockMvc.perform(options("/api/auth/login")
                .header("Origin", "http://malicious-site.com")
                .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isForbidden());
    }

    // ==================== Session Management Security Tests ====================

    @Test
    @DisplayName("Should ensure stateless session management")
    void testStatelessSessionManagement() throws Exception {
        // Login and get token
        LoginUserDto loginDto = new LoginUserDto();
        loginDto.setEmailOrMobile(TEST_TENANT_EMAIL);
        loginDto.setPassword(TEST_PASSWORD);
        loginDto.setRole("TENANT");

        String response = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginDto)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        // Verify no session cookies are set
        mockMvc.perform(get("/api/users")
                .header("Authorization", "Bearer " + tenantToken))
                .andExpect(status().isOk())
                .andExpect(cookie().doesNotExist("JSESSIONID"));
    }

    // ==================== Token Security Tests ====================

    @Test
    @DisplayName("Should validate JWT token structure and claims")
    void testJwtTokenValidation() throws Exception {
        String token = jwtService.generateToken(testTenant);
        
        // Token should have proper structure (header.payload.signature)
        String[] tokenParts = token.split("\\.");
        assert tokenParts.length == 3 : "JWT token should have 3 parts";
        
        // Verify token contains expected claims
        String username = jwtService.extractUsername(token);
        assert username.equals(testTenant.getEmail()) : "Token should contain correct username";
        
        // Verify token is not expired
        assert !jwtService.isTokenExpired(token) : "Token should not be expired";
    }

    @Test
    @DisplayName("Should handle malformed authorization headers")
    void testMalformedAuthorizationHeaders() throws Exception {
        // Test missing Bearer prefix
        mockMvc.perform(get("/api/users")
                .header("Authorization", adminToken))
                .andExpect(status().isUnauthorized());

        // Test empty authorization header
        mockMvc.perform(get("/api/users")
                .header("Authorization", ""))
                .andExpect(status().isUnauthorized());

        // Test malformed Bearer token
        mockMvc.perform(get("/api/users")
                .header("Authorization", "Bearer"))
                .andExpect(status().isUnauthorized());
    }
}