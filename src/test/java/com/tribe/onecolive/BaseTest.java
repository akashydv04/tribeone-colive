package com.tribe.onecolive;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.model.Role;
import com.tribe.onecolive.repository.UserRepository;
import com.tribe.onecolive.service.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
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
public abstract class BaseTest {

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    protected UserRepository userRepository;

    @Autowired
    protected JwtService jwtService;

    @Autowired
    protected PasswordEncoder passwordEncoder;

    @Autowired
    protected UserDetailsService userDetailsService;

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
    protected void setUp() {
        setupTestUsers();
        generateTokens();
    }

    /**
     * Set up test users with different roles
     */
    private void setupTestUsers() {
        // Create and save test users to database for authentication
        testAdmin = createAndSaveTestUser(TEST_ADMIN_EMAIL, "Admin User", Role.APP_ADMIN, "1234567890");
        testManager = createAndSaveTestUser(TEST_MANAGER_EMAIL, "Manager User", Role.APP_MANAGER, "1234567891");
        testOwner = createAndSaveTestUser(TEST_OWNER_EMAIL, "Property Owner", Role.PROPERTY_OWNER, "1234567892");
        testTenant = createAndSaveTestUser(TEST_TENANT_EMAIL, "Tenant User", Role.TENANT, "1234567893");
    }

    /**
     * Create and save a test user to database
     */
    private User createAndSaveTestUser(String email, String name, Role role, String mobile) {
        // Check if user already exists
        Optional<User> existingUser = userRepository.findByEmail(email);
        if (existingUser.isPresent()) {
            User user = existingUser.get();
            // Ensure roles are set for existing user
            if (user.getRoles().isEmpty()) {
                Set<Role> roles = new HashSet<>();
                roles.add(role);
                user.setRoles(roles);
                user.setLoggedInRole(role.toString());
                return userRepository.save(user);
            }
            return user;
        }
        
        User user = new User();
        user.setEmail(email);
        user.setName(name);
        Set<Role> roles = new HashSet<>();
        roles.add(role);
        user.setRoles(roles);
        user.setMobileNumber(mobile);
        user.setPassword(passwordEncoder.encode(TEST_PASSWORD));
        user.setGender("Male");
        user.setDateOfBirth("1990-01-01");
        user.setNewUser(false);
        user.setDateOfOnboarding("2024-01-01");
        user.setLoggedInRole(role.toString());
        
        return userRepository.save(user);
    }
    


    /**
     * Generate JWT tokens for test users
     */
    private void generateTokens() {
        // Use the saved test users for token generation
        if (testAdmin != null) {
            adminToken = jwtService.generateToken((UserDetails) testAdmin);
        }
        if (testManager != null) {
            managerToken = jwtService.generateToken((UserDetails) testManager);
        }
        if (testOwner != null) {
            ownerToken = jwtService.generateToken((UserDetails) testOwner);
        }
        if (testTenant != null) {
            tenantToken = jwtService.generateToken((UserDetails) testTenant);
        }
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
    protected String toJson(Object object) {
        try {
            return objectMapper.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error converting object to JSON", e);
        }
    }

    /**
     * Convert JSON string to object
     */
    protected <T> T fromJson(String json, Class<T> clazz) throws JsonProcessingException {
        return objectMapper.readValue(json, clazz);
    }

    /**
     * Clean up test data after each test
     */
    protected void cleanupTestData() {
        // This method can be overridden by subclasses for specific cleanup
    }
}