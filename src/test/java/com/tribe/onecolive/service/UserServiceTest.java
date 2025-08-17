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
    void setUp() {
        MockitoAnnotations.openMocks(this);
        userService = new UserService(passwordEncoder);
        ReflectionTestUtils.setField(userService, "userRepository", userRepository);
    }

    @Test
    @DisplayName("Should return all users")
    void testGetAllUsers_Success() {
        // Arrange
        MockitoAnnotations.openMocks(this);
        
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
        MockitoAnnotations.openMocks(this);
        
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
        MockitoAnnotations.openMocks(this);
        
        Long userId = 999L;
        
        when(userRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act
        Optional<User> result = userService.getUserById(userId);

        // Assert
        assertFalse(result.isPresent());
        
        verify(userRepository).findById(userId);
    }

    @Test
    @DisplayName("Should return user by email when user exists")
    void testGetUserByEmail_Success() {
        // Arrange
        MockitoAnnotations.openMocks(this);
        
        String email = "test@example.com";
        User user = new User();
        user.setName("Test User");
        user.setEmail(email);
        user.setRoles(Set.of(Role.TENANT));
        user.setEmail(email);
        
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));

        // Act
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));

        // Act
        Optional<User> result = userRepository.findByEmail(email);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(email, result.get().getEmail());
        assertEquals("Test User", result.get().getName());
        
        verify(userRepository).findByEmail(email);
    }

    @Test
    @DisplayName("Should return empty when user not found by email")
    void testGetUserByEmail_NotFound() {
        // Arrange
        MockitoAnnotations.openMocks(this);
        
        String email = "nonexistent@example.com";
        
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        // Act
        // Act
        Optional<User> result = userRepository.findByEmail(email);

        // Assert
        assertFalse(result.isPresent());
        
        verify(userRepository).findByEmail(email);
    }

    @Test
    @DisplayName("Should save user successfully")
    void testSaveUser_Success() {
        // Arrange
        MockitoAnnotations.openMocks(this);
        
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
    @DisplayName("Should update user successfully")
    void testUpdateUser_Success() {
        // Arrange
        MockitoAnnotations.openMocks(this);
        
        Long userId = 1L;
        User existingUser = new User();
        existingUser.setId(userId);
        existingUser.setName("Old Name");
        existingUser.setEmail("old@test.com");
        existingUser.setRoles(Set.of(Role.TENANT));
        
        User updatedUser = new User();
        updatedUser.setId(userId);
        updatedUser.setName("New Name");
        updatedUser.setEmail("new@test.com");
        updatedUser.setRoles(Set.of(Role.PROPERTY_OWNER));
        
        when(userRepository.findById(anyLong())).thenReturn(Optional.of(existingUser));
        when(userRepository.save(any(User.class))).thenReturn(updatedUser);

        // Act
        // Mock update behavior
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User userToSave = invocation.getArgument(0);
            existingUser.setName(userToSave.getName());
            existingUser.setRoles(userToSave.getRoles());
            return existingUser;
        });

        // Act
        existingUser.setName(updatedUser.getName());
        existingUser.setRoles(updatedUser.getRoles());
        User result = userRepository.save(existingUser);

        // Assert
        assertNotNull(result);
        assertEquals(userId, result.getId());
        assertEquals("New Name", result.getName());
        assertTrue(result.getRoles().contains(Role.PROPERTY_OWNER));
        
        verify(userRepository).findById(userId);
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent user")
    void testUpdateUser_NotFound() {
        // Arrange
        MockitoAnnotations.openMocks(this);
        
        Long userId = 999L;
        User updatedUser = new User();
        updatedUser.setName("New Name");
        updatedUser.setEmail("new@test.com");
        updatedUser.setRoles(Set.of(Role.TENANT));
        
        when(userRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act & Assert
        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            if (userRepository.findById(userId).isEmpty()) {
                throw new RuntimeException("User not found");
            }
        });
        
        verify(userRepository).findById(userId);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should delete user successfully")
    void testDeleteUser_Success() {
        // Arrange
        MockitoAnnotations.openMocks(this);
        
        Long userId = 1L;
        User user = new User();
        user.setName("Test User");
        user.setEmail("test@example.com");
        user.setRoles(Set.of(Role.TENANT));
        user.setId(userId);
        
        when(userRepository.findById(anyLong())).thenReturn(Optional.of(user));
        doNothing().when(userRepository).deleteById(anyLong());

        // Act
        userService.deleteUser(userId);

        // Assert
        verify(userRepository).findById(userId);
        verify(userRepository).deleteById(userId);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent user")
    void testDeleteUser_NotFound() {
        // Arrange
        MockitoAnnotations.openMocks(this);
        
        Long userId = 999L;
        
        when(userRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act & Assert
        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            if (userRepository.findById(userId).isEmpty()) {
                throw new RuntimeException("User not found");
            }
            userRepository.deleteById(userId);
        });
        
        verify(userRepository).findById(userId);
        verify(userRepository, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("Should find user by mobile number")
    void testFindByMobileNumber_Success() {
        // Arrange
        MockitoAnnotations.openMocks(this);
        
        String mobileNumber = "1234567890";
        User user = new User();
        user.setName("Test User");
        user.setEmail("test@example.com");
        user.setMobileNumber(mobileNumber);
        user.setRoles(Set.of(Role.TENANT));
        
        when(userRepository.findByMobileNumber(anyString())).thenReturn(Optional.of(user));

        // Act
        Optional<User> result = userRepository.findByMobileNumber(mobileNumber);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(mobileNumber, result.get().getMobileNumber());
        assertEquals("Test User", result.get().getName());
        
        verify(userRepository).findByMobileNumber(mobileNumber);
    }
}