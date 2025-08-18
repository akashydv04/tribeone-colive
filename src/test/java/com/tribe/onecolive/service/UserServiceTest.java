package com.tribe.onecolive.service;

import com.tribe.onecolive.BaseTest;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.model.Role;
import com.tribe.onecolive.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;
import java.util.List;
import java.util.ArrayList;
import java.util.Set;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("test")
class UserServiceTest extends BaseTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private UserService userService;

    @BeforeEach
    @Override
    protected void setUp() {
        MockitoAnnotations.openMocks(this);
        userService = new UserService(passwordEncoder);
        ReflectionTestUtils.setField(userService, "userRepository", userRepository);
    }

    @Test
    @DisplayName("Should return all users")
    void testGetAllUsers_Success() {
        // Arrange
        
        List<User> users = new ArrayList<>();
        User user1 = new User();
        user1.setName("User One");
        user1.setEmail("user1@test.com");
        user1.setRoles(Set.of(Role.TENANT));
        
        User user2 = new User();
        user2.setName("User Two");
        user2.setEmail("user2@test.com");
        user2.setRoles(Set.of(Role.PROPERTY_OWNER));
        users.add(user1);
        users.add(user2);
        
        when(userRepository.findAll()).thenReturn(users);

        // Act
        List<User> result = userService.getAllUsers();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("User One", result.get(0).getName());
        assertEquals("User Two", result.get(1).getName());
        
        verify(userRepository).findAll();
    }

    @Test
    @DisplayName("Should return user by ID when user exists")
    void testGetUserById_Success() {
        // Arrange
        
        Long userId = 1L;
        User user = new User();
        user.setName("Test User");
        user.setEmail("test@example.com");
        user.setRoles(Set.of(Role.TENANT));
        user.setId(userId);
        
        when(userRepository.findById(anyLong())).thenReturn(Optional.of(user));

        // Act
        Optional<User> result = userService.getUserById(userId);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(userId, result.get().getId());
        assertEquals("Test User", result.get().getName());
        
        verify(userRepository).findById(userId);
    }

    @Test
    @DisplayName("Should return empty when user not found by ID")
    void testGetUserById_NotFound() {
        // Arrange
        Long userId = 999L;
        
        when(userRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act
        Optional<User> result = userService.getUserById(userId);

        // Assert
        assertFalse(result.isPresent());
        
        verify(userRepository).findById(userId);
    }

    @Test
    @DisplayName("Should authenticate user with valid credentials")
    void testAuthenticateUser_Success() {
        // Arrange
        String email = "test@example.com";
        String password = "password123";
        User user = new User();
        user.setName("Test User");
        user.setEmail(email);
        user.setPassword(password);
        user.setRoles(Set.of(Role.TENANT));
        
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));

        // Act
        User result = userService.authenticateUser(email, password);

        // Assert
        assertNotNull(result);
        assertEquals(email, result.getEmail());
        assertEquals("Test User", result.getName());
        
        verify(userRepository).findByEmail(email);
    }

    @Test
    @DisplayName("Should save user successfully")
    void testSaveUser_Success() {
        // Arrange
        
        User user = new User();
        user.setName("New User");
        user.setEmail("new@test.com");
        user.setPassword("password123");
        user.setRoles(Set.of(Role.TENANT));
        
        User savedUser = new User();
        savedUser.setName("New User");
        savedUser.setEmail("new@test.com");
        savedUser.setPassword("encodedPassword");
        savedUser.setRoles(Set.of(Role.TENANT));
        savedUser.setId(1L);
        
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        // Act
        User result = userService.saveUser(user);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("New User", result.getName());
        assertTrue(result.getRoles().contains(Role.TENANT));
        
        verify(userRepository).save(user);
    }

    @Test
    @DisplayName("Should save user successfully when updating")
    void testUpdateUser_Success() {
        // Arrange
        User userToUpdate = new User();
        userToUpdate.setName("Updated User");
        userToUpdate.setEmail("updated@test.com");
        userToUpdate.setPassword("newPassword123");
        userToUpdate.setRoles(Set.of(Role.PROPERTY_OWNER));
        
        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setName("Updated User");
        savedUser.setEmail("updated@test.com");
        savedUser.setPassword("encodedNewPassword");
        savedUser.setRoles(Set.of(Role.PROPERTY_OWNER));
        
        when(passwordEncoder.encode("newPassword123")).thenReturn("encodedNewPassword");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        // Act
        User result = userService.saveUser(userToUpdate);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Updated User", result.getName());
        assertEquals("encodedNewPassword", result.getPassword());
        assertTrue(result.getRoles().contains(Role.PROPERTY_OWNER));
        
        verify(passwordEncoder).encode("newPassword123");
        verify(userRepository).save(userToUpdate);
    }

    @Test
    @DisplayName("Should return empty optional when user not found by ID")
    void testGetUserById_UserNotFound() {
        // Arrange
        Long userId = 999L;
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // Act
        Optional<User> result = userService.getUserById(userId);

        // Assert
        assertFalse(result.isPresent());
        verify(userRepository).findById(userId);
    }

    @Test
    @DisplayName("Should delete user successfully")
    void testDeleteUser_Success() {
        // Arrange
        Long userId = 1L;
        doNothing().when(userRepository).deleteById(anyLong());

        // Act
        userService.deleteUser(userId);

        // Assert
        verify(userRepository).deleteById(userId);
    }

    @Test
    @DisplayName("Should delete user successfully even if user does not exist")
    void testDeleteUser_NotFound() {
        // Arrange
        Long userId = 999L;
        
        // UserService.deleteUser() calls userRepository.deleteById() directly
        // It doesn't check if user exists first, so no exception is thrown
        doNothing().when(userRepository).deleteById(userId);

        // Act
        userService.deleteUser(userId);
        
        // Assert
        verify(userRepository).deleteById(userId);
    }

    @Test
    @DisplayName("Should check if email or mobile is taken")
    void testIsEmailOrMobileTaken_Success() {
        // Arrange
        String email = "test@example.com";
        String mobileNumber = "1234567890";
        User user = new User();
        user.setEmail(email);
        user.setMobileNumber(mobileNumber);
        
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(userRepository.findByMobileNumber(mobileNumber)).thenReturn(Optional.empty());

        // Act
        boolean emailTaken = userService.isEmailOrMobileTaken(email, null);
        boolean mobileTaken = userService.isEmailOrMobileTaken(null, mobileNumber);
        boolean bothTaken = userService.isEmailOrMobileTaken(email, mobileNumber);

        // Assert
        assertTrue(emailTaken);
        assertFalse(mobileTaken);
        assertTrue(bothTaken); // Returns true because email is found, mobile check is skipped
        
        verify(userRepository, times(2)).findByEmail(email); // Called twice: once for emailTaken, once for bothTaken
        verify(userRepository, times(1)).findByMobileNumber(mobileNumber); // Called once: only for mobileTaken (bothTaken returns early when email is found)
    }
}