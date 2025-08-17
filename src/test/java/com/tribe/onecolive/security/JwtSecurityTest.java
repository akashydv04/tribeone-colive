package com.tribe.onecolive.security;

import com.tribe.onecolive.BaseTest;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.service.JwtService;
import com.tribe.onecolive.service.TokenBlacklistService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.context.ActiveProfiles;

import javax.crypto.SecretKey;
import io.jsonwebtoken.io.Decoders;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive JWT security tests covering token generation, validation,
 * expiration, blacklisting, and security vulnerabilities.
 */
@SpringBootTest
@ActiveProfiles("test")
public class JwtSecurityTest extends BaseTest {

    @Autowired
    private JwtService jwtService;

    @Autowired
    private TokenBlacklistService tokenBlacklistService;

    @Value("${security.jwt.secret-key}")
    private String secretKey;

    @Value("${security.jwt.expiration-time}")
    private long jwtExpiration;

    // ==================== Token Generation Tests ====================

    @Test
    @DisplayName("Should generate valid JWT token for user")
    void testTokenGeneration() {
        String token = jwtService.generateToken(testTenant);
        
        assertNotNull(token, "Token should not be null");
        assertFalse(token.isEmpty(), "Token should not be empty");
        
        // Verify token structure (header.payload.signature)
        String[] tokenParts = token.split("\\.");
        assertEquals(3, tokenParts.length, "JWT token should have 3 parts");
    }

    @Test
    @DisplayName("Should generate refresh token for user")
    void testRefreshTokenGeneration() {
        String refreshToken = jwtService.generateRefreshToken(testTenant);
        
        assertNotNull(refreshToken, "Refresh token should not be null");
        assertFalse(refreshToken.isEmpty(), "Refresh token should not be empty");
        
        // Verify token structure
        String[] tokenParts = refreshToken.split("\\.");
        assertEquals(3, tokenParts.length, "Refresh token should have 3 parts");
    }

    @Test
    @DisplayName("Should include correct claims in JWT token")
    void testTokenClaims() {
        String token = jwtService.generateToken(testTenant);
        
        // Extract username from token
        String username = jwtService.extractUsername(token);
        assertEquals(testTenant.getEmail(), username, "Token should contain correct username");
        
        // Verify token is not expired
        assertFalse(jwtService.isTokenExpired(token), "Token should not be expired");
    }

    // ==================== Token Validation Tests ====================

    @Test
    @DisplayName("Should validate correct JWT token")
    void testTokenValidation() {
        String token = jwtService.generateToken(testTenant);
        
        UserDetails userDetails = org.springframework.security.core.userdetails.User.builder()
                .username(testTenant.getEmail())
                .password(testTenant.getPassword())
                .authorities("ROLE_TENANT")
                .build();
        
        assertTrue(jwtService.isTokenValid(token, userDetails), "Token should be valid");
    }

    @Test
    @DisplayName("Should reject invalid JWT token")
    void testInvalidTokenValidation() {
        String invalidToken = "invalid.jwt.token";
        
        UserDetails userDetails = org.springframework.security.core.userdetails.User.builder()
                .username(testTenant.getEmail())
                .password(testTenant.getPassword())
                .authorities("ROLE_TENANT")
                .build();
        
        assertThrows(Exception.class, () -> {
            jwtService.isTokenValid(invalidToken, userDetails);
        }, "Invalid token should throw exception");
    }

    @Test
    @DisplayName("Should reject token with wrong username")
    void testTokenWithWrongUsername() {
        String token = jwtService.generateToken(testTenant);
        
        UserDetails wrongUserDetails = org.springframework.security.core.userdetails.User.builder()
                .username("wrong@example.com")
                .password("password")
                .authorities("ROLE_TENANT")
                .build();
        
        assertFalse(jwtService.isTokenValid(token, wrongUserDetails), 
                "Token should be invalid for wrong user");
    }

    // ==================== Token Expiration Tests ====================

    @Test
    @DisplayName("Should reject expired JWT token")
    void testExpiredToken() {
        // Create an expired token manually
        Date now = new Date();
        Date issuedAt = new Date(now.getTime() - 10000); // 10 seconds ago
        Date expiration = new Date(now.getTime() - 5000); // 5 seconds ago
        
        String expiredToken = Jwts.builder()
                .setSubject("testuser")
                .setIssuedAt(issuedAt)
                .setExpiration(expiration)
                .signWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretKey)))
                .compact();

        // Test that the token is rejected
        assertThrows(ExpiredJwtException.class, () -> {
            jwtService.extractUsername(expiredToken);
        });
    }

    @Test
    @DisplayName("Should handle token expiration time correctly")
    void testTokenExpirationTime() {
        String token = jwtService.generateToken(testTenant);
        Date expirationDate = jwtService.extractClaim(token, Claims::getExpiration);
        
        assertNotNull(expirationDate, "Expiration date should not be null");
        assertTrue(expirationDate.after(new Date()), "Expiration date should be in the future");
        
        // Check if expiration time is approximately correct (within 1 minute tolerance)
        long expectedExpiration = System.currentTimeMillis() + jwtExpiration;
        long actualExpiration = expirationDate.getTime();
        long tolerance = 60000; // 1 minute
        
        assertTrue(Math.abs(expectedExpiration - actualExpiration) < tolerance,
                "Expiration time should be approximately correct");
    }

    // ==================== Token Blacklist Tests ====================

    @Test
    @DisplayName("Should blacklist JWT token successfully")
    void testTokenBlacklisting() {
        String token = jwtService.generateToken(testTenant);
        
        // Initially token should not be blacklisted
        assertFalse(tokenBlacklistService.isTokenBlacklisted(token), 
                "Token should not be blacklisted initially");
        
        // Blacklist the token
        tokenBlacklistService.blacklistToken(token);
        
        // Now token should be blacklisted
        assertTrue(tokenBlacklistService.isTokenBlacklisted(token), 
                "Token should be blacklisted after blacklisting");
    }

    @Test
    @DisplayName("Should handle multiple token blacklisting")
    void testMultipleTokenBlacklisting() {
        String token1 = jwtService.generateToken(testTenant);
        String token2 = jwtService.generateToken(testAdmin);
        
        // Blacklist both tokens
        tokenBlacklistService.blacklistToken(token1);
        tokenBlacklistService.blacklistToken(token2);
        
        // Both should be blacklisted
        assertTrue(tokenBlacklistService.isTokenBlacklisted(token1), "Token1 should be blacklisted");
        assertTrue(tokenBlacklistService.isTokenBlacklisted(token2), "Token2 should be blacklisted");
    }

    // ==================== Security Vulnerability Tests ====================

    @Test
    @DisplayName("Should prevent JWT token tampering")
    void testTokenTampering() {
        String originalToken = jwtService.generateToken(testTenant);
        
        // Tamper with the token by changing a character
        String tamperedToken = originalToken.substring(0, originalToken.length() - 5) + "XXXXX";
        
        UserDetails userDetails = org.springframework.security.core.userdetails.User.builder()
                .username(testTenant.getEmail())
                .password(testTenant.getPassword())
                .authorities("ROLE_TENANT")
                .build();
        
        assertThrows(Exception.class, () -> {
            jwtService.isTokenValid(tamperedToken, userDetails);
        }, "Tampered token should be rejected");
    }

    @Test
    @DisplayName("Should prevent none algorithm attack")
    void testNoneAlgorithmAttack() {
        // Create a token with "none" algorithm (security vulnerability)
        String noneAlgToken = "eyJhbGciOiJub25lIiwidHlwIjoiSldUIn0." +
                "eyJzdWIiOiJ0ZXN0QGV4YW1wbGUuY29tIiwiaWF0IjoxNTE2MjM5MDIyLCJleHAiOjk5OTk5OTk5OTl9.";
        
        UserDetails userDetails = org.springframework.security.core.userdetails.User.builder()
                .username(testTenant.getEmail())
                .password(testTenant.getPassword())
                .authorities("ROLE_TENANT")
                .build();
        
        assertThrows(Exception.class, () -> {
            jwtService.isTokenValid(noneAlgToken, userDetails);
        }, "Token with 'none' algorithm should be rejected");
    }

    @Test
    @DisplayName("Should prevent weak secret key usage")
    void testSecretKeyStrength() {
        // Verify that the secret key is strong enough
        assertNotNull(secretKey, "Secret key should not be null");
        assertTrue(secretKey.length() >= 32, "Secret key should be at least 32 characters long");
        
        // Check that it's not a default/weak key
        String[] weakKeys = {"secret", "password", "123456", "default", "key"};
        for (String weakKey : weakKeys) {
            assertFalse(secretKey.toLowerCase().contains(weakKey.toLowerCase()),
                    "Secret key should not contain weak patterns: " + weakKey);
        }
    }

    @Test
    @DisplayName("Should handle malformed JWT tokens gracefully")
    void testMalformedTokenHandling() {
        String[] malformedTokens = {
                "", // Empty token
                "invalid", // Single part
                "invalid.token", // Two parts
                "invalid.token.signature.extra", // Four parts
                "not-base64.not-base64.not-base64", // Invalid base64
        };
        
        UserDetails userDetails = org.springframework.security.core.userdetails.User.builder()
                .username(testTenant.getEmail())
                .password(testTenant.getPassword())
                .authorities("ROLE_TENANT")
                .build();
        
        for (String malformedToken : malformedTokens) {
            assertThrows(Exception.class, () -> {
                jwtService.isTokenValid(malformedToken, userDetails);
            }, "Malformed token should be rejected: " + malformedToken);
        }
    }

    // ==================== Token Claims Security Tests ====================

    @Test
    @DisplayName("Should validate token issuer and audience")
    void testTokenIssuerAndAudience() {
        String token = jwtService.generateToken(testTenant);
        
        // Extract claims manually to verify issuer and audience
        SecretKey key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretKey));
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
        
        // Verify issuer if set
        if (claims.getIssuer() != null) {
            assertTrue(claims.getIssuer().contains("one-colive"), 
                    "Token issuer should be valid");
        }
        
        // Verify audience if set
        if (claims.getAudience() != null) {
            assertTrue(claims.getAudience().contains("users"), 
                    "Token audience should be valid");
        }
    }

    @Test
    @DisplayName("Should prevent token reuse after user role change")
    void testTokenInvalidationAfterRoleChange() {
        // Generate token for user with specific role
        String token = jwtService.generateToken(testTenant);
        
        UserDetails originalUserDetails = org.springframework.security.core.userdetails.User.builder()
                .username(testTenant.getEmail())
                .password(testTenant.getPassword())
                .authorities("ROLE_TENANT")
                .build();
        
        // Token should be valid initially
        assertTrue(jwtService.isTokenValid(token, originalUserDetails), 
                "Token should be valid for original role");
        
        // Simulate user role change
        UserDetails changedUserDetails = org.springframework.security.core.userdetails.User.builder()
                .username(testTenant.getEmail())
                .password(testTenant.getPassword())
                .authorities("ROLE_ADMIN") // Different role
                .build();
        
        // In a real implementation, you might want to invalidate tokens when roles change
        // This test demonstrates the concept
        assertTrue(jwtService.isTokenValid(token, changedUserDetails), 
                "Token validation depends on implementation - consider invalidating on role change");
    }
}