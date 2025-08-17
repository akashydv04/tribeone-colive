package com.tribe.onecolive.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.repository.UserRepository;
import com.tribe.onecolive.service.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Test configuration class providing common test utilities and setup.
 * This configuration is active only during testing.
 */
@TestConfiguration
@Profile("test")
@TestPropertySource(locations = "classpath:application-test.properties")
public class TestConfig {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    /**
     * Provides a configured ObjectMapper for test serialization/deserialization
     */
    @Bean
    @Primary
    public ObjectMapper testObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.findAndRegisterModules();
        return mapper;
    }

    /**
     * Provides a mock JavaMailSender for testing
     */
    @Bean
    @Primary
    public JavaMailSender javaMailSender() {
        return new JavaMailSenderImpl();
    }

    /**
     * Test data initialization/**
     * Creates test users with different roles for integration testing
     * Uses ContextRefreshedEvent to ensure database schema is ready
     */
    @EventListener(ContextRefreshedEvent.class)
    public void initTestData() {
        createTestUsersIfNotExists();
    }

    private void createTestUsersIfNotExists() {
        // Create test admin user
        createUserIfNotExists(
            "admin@test.com",
            "Test Admin",
            "1234567890",
            "ADMIN",
            "testpass123"
        );

        // Create test manager user
        createUserIfNotExists(
            "manager@test.com",
            "Test Manager",
            "1234567891",
            "MANAGER",
            "testpass123"
        );

        // Create test property owner user
        createUserIfNotExists(
            "owner@test.com",
            "Test Owner",
            "1234567892",
            "PROPERTY_OWNER",
            "testpass123"
        );

        // Create test tenant user
        createUserIfNotExists(
            "tenant@test.com",
            "Test Tenant",
            "1234567893",
            "TENANT",
            "testpass123"
        );
    }

    private void createUserIfNotExists(String email, String name, String mobile, String role, String password) {
        Optional<User> existingUser = userRepository.findByEmail(email);
        if (existingUser.isEmpty()) {
            User user = new User();
            user.setEmail(email);
            user.setName(name);
            user.setMobileNumber(mobile);
            user.setLoggedInRole(role);
            user.setPassword(passwordEncoder.encode(password));
            user.setNewUser(false);
            userRepository.save(user);
        }
    }

    /**
     * Utility method to generate JWT tokens for test users
     */
    public String generateTestToken(String email) {
        Optional<User> user = userRepository.findByEmail(email);
        if (user.isPresent()) {
            return jwtService.generateToken(user.get());
        }
        throw new RuntimeException("Test user not found: " + email);
    }

    /**
     * Utility method to generate refresh tokens for test users
     */
    public String generateTestRefreshToken(String email) {
        Optional<User> user = userRepository.findByEmail(email);
        if (user.isPresent()) {
            return jwtService.generateRefreshToken(user.get());
        }
        throw new RuntimeException("Test user not found: " + email);
    }

    /**
     * Clean up test data after tests
     */
    public void cleanupTestData() {
        // Remove test users
        userRepository.findByEmail("admin@test.com").ifPresent(userRepository::delete);
        userRepository.findByEmail("manager@test.com").ifPresent(userRepository::delete);
        userRepository.findByEmail("owner@test.com").ifPresent(userRepository::delete);
        userRepository.findByEmail("tenant@test.com").ifPresent(userRepository::delete);
    }
}