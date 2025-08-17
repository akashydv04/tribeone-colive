package com.tribe.onecolive;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.model.Role;
import com.tribe.onecolive.repository.UserRepository;
import com.tribe.onecolive.service.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.Set;
import java.util.HashSet;

/**
 * Base test class providing common testing utilities and configurations.
 * All test classes should extend this class to inherit common setup.
 */
@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(locations = "classpath:application-test.properties")
@Transactional
public abstract class BaseTest {

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    protected UserRepository userRepository;

    @Autowired
    protected JwtService jwtService;

    @Autowired
    protected PasswordEncoder passwordEncoder;

    // Test user constants
    protected static final String TEST_ADMIN_EMAIL = "admin@test.com";
    protected static final String TEST_MANAGER_EMAIL = "manager@test.com";
    protected static final String TEST_OWNER_EMAIL = "owner@test.com";
    protected static final String TEST_TENANT_EMAIL = "tenant@test.com";
    protected static final String TEST_PASSWORD = "password123";
    protected static final String TEST_MOBILE = "1234567890";

    // Test users
    protected User testAdmin;
    protected User testManager;
    protected User testOwner;
    protected User testTenant;

    // JWT tokens
    protected String adminToken;
    protected String managerToken;
    protected String ownerToken;
    protected String tenantToken;

    @BeforeEach
    void setUp() {
        setupTestUsers();
        generateTokens();
    }

    /**
     * Set up test users with different roles
     */
    private void setupTestUsers() {
        // Create test admin
        testAdmin = createTestUser(TEST_ADMIN_EMAIL, "Admin User", Role.APP_ADMIN, "1234567890");
        
        // Create test manager
        testManager = createTestUser(TEST_MANAGER_EMAIL, "Manager User", Role.APP_MANAGER, "1234567891");
        
        // Create test property owner
        testOwner = createTestUser(TEST_OWNER_EMAIL, "Property Owner", Role.PROPERTY_OWNER, "1234567892");
        
        // Create test tenant
        testTenant = createTestUser(TEST_TENANT_EMAIL, "Tenant User", Role.TENANT, "1234567893");
    }

    /**
     * Create a test user with the given parameters
     */
    private User createTestUser(String email, String name, Role role, String mobile) {
        Optional<User> existingUser = userRepository.findByEmail(email);
        if (existingUser.isPresent()) {
            return existingUser.get();
        }

        User user = new User();
        user.setEmail(email);
        user.setName(name);
        Set<Role> roles = new HashSet<>();
        roles.add(role);
        user.setRoles(roles);
        user.setMobileNumber(mobile);
        user.setPassword(passwordEncoder.encode(TEST_PASSWORD));
        
        return userRepository.save(user);
    }

    /**
     * Generate JWT tokens for all test users
     */
    private void generateTokens() {
        adminToken = jwtService.generateToken(testAdmin);
        managerToken = jwtService.generateToken(testManager);
        ownerToken = jwtService.generateToken(testOwner);
        tenantToken = jwtService.generateToken(testTenant);
    }

    /**
     * Get authorization header with Bearer token
     */
    protected String getAuthHeader(String token) {
        return "Bearer " + token;
    }

    /**
     * Get admin authorization header
     */
    protected String getAdminAuthHeader() {
        return getAuthHeader(adminToken);
    }

    /**
     * Get manager authorization header
     */
    protected String getManagerAuthHeader() {
        return getAuthHeader(managerToken);
    }

    /**
     * Get property owner authorization header
     */
    protected String getOwnerAuthHeader() {
        return getAuthHeader(ownerToken);
    }

    /**
     * Get tenant authorization header
     */
    protected String getTenantAuthHeader() {
        return getAuthHeader(tenantToken);
    }



    /**
     * Convert object to JSON string
     */
    protected String toJson(Object object) throws Exception {
        return objectMapper.writeValueAsString(object);
    }

    /**
     * Convert JSON string to object
     */
    protected <T> T fromJson(String json, Class<T> clazz) throws Exception {
        return objectMapper.readValue(json, clazz);
    }

    /**
     * Clean up test data after each test
     */
    protected void cleanupTestData() {
        // This method can be overridden by subclasses for specific cleanup
    }
}