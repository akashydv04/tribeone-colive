package com.tribe.onecolive.service;

import com.tribe.onecolive.BaseTest;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.model.Role;
import com.tribe.onecolive.model.LoginUserDto;
import com.tribe.onecolive.model.RegisterUserDto;
import com.tribe.onecolive.repository.UserRepository;
import com.tribe.onecolive.exception.UserAlreadyExistsException;
import com.tribe.onecolive.exception.InvalidCredentialsException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;
import java.util.Set;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("test")
class AuthenticationServiceTest extends BaseTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthenticationService authenticationService;

    @Test
    @DisplayName("Should successfully register a new user")
    void testRegisterUser_Success() {
        // Arrange
        
        RegisterUserDto registerDto = new RegisterUserDto();
        registerDto.setEmail("newuser@test.com");
        registerDto.setFullName("New User");
        registerDto.setMobileNumber("9876543210");
        registerDto.setPassword("password123");
        
        // Set roles for the registration DTO
        Set<Role> registerRoles = new HashSet<>();
        registerRoles.add(Role.TENANT);
        registerDto.setRoles(registerRoles);

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(userRepository.findByMobileNumber(anyString())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        
        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setEmail(registerDto.getEmail());
        savedUser.setName(registerDto.getFullName());
        savedUser.setMobileNumber(registerDto.getMobileNumber());
        savedUser.setPassword("encodedPassword");
        Set<Role> roles = new HashSet<>();
        roles.add(Role.TENANT);
        savedUser.setRoles(roles);
        
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        // Act
        User result = authenticationService.signup(registerDto);

        // Assert
        assertNotNull(result);
        assertEquals(registerDto.getEmail(), result.getEmail());
        assertEquals(registerDto.getFullName(), result.getName());
        assertEquals(registerDto.getMobileNumber(), result.getMobileNumber());
        assertTrue(result.getRoles().contains(Role.TENANT));
        
        verify(userRepository).findByEmail(registerDto.getEmail());
        verify(userRepository).findByMobileNumber(registerDto.getMobileNumber());
        verify(passwordEncoder).encode(registerDto.getPassword());
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception when email already exists")
    void testRegisterUser_EmailAlreadyExists() {
        // Arrange
        
        RegisterUserDto registerDto = new RegisterUserDto();
        registerDto.setEmail("existing@test.com");
        registerDto.setFullName("New User");
        registerDto.setMobileNumber("9876543210");
        registerDto.setPassword("password123");

        User existingUser = new User();
        existingUser.setEmail(registerDto.getEmail());
        
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(existingUser));

        // Act & Assert
        assertThrows(UserAlreadyExistsException.class, () -> {
            authenticationService.signup(registerDto);
        });
        
        verify(userRepository).findByEmail(registerDto.getEmail());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception when mobile number already exists")
    void testRegisterUser_MobileAlreadyExists() {
        // Arrange
        
        RegisterUserDto registerDto = new RegisterUserDto();
        registerDto.setEmail("newuser@test.com");
        registerDto.setFullName("New User");
        registerDto.setMobileNumber("9876543210");
        registerDto.setPassword("password123");

        User existingUser = new User();
        existingUser.setMobileNumber(registerDto.getMobileNumber());
        
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(userRepository.findByMobileNumber(anyString())).thenReturn(Optional.of(existingUser));

        // Act & Assert
        assertThrows(UserAlreadyExistsException.class, () -> {
            authenticationService.signup(registerDto);
        });
        
        verify(userRepository).findByEmail(registerDto.getEmail());
        verify(userRepository).findByMobileNumber(registerDto.getMobileNumber());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should successfully authenticate user with valid credentials")
    void testAuthenticateUser_Success() {
        // Arrange
        LoginUserDto loginDto = new LoginUserDto();
        loginDto.setEmailOrMobile("user@test.com");
        loginDto.setPassword("password123");
        loginDto.setRole("TENANT");

        User user = new User();
        user.setEmail("user@test.com");
        user.setPassword("encodedPassword");
        
        // Set up user roles
        Set<Role> roles = new HashSet<>();
        roles.add(Role.TENANT);
        user.setRoles(roles);
        
        // Debug: Let's verify the mock is working by using any() matchers first
        when(userRepository.findByEmail(any(String.class))).thenReturn(Optional.of(user));
        when(userRepository.findByMobileNumber(any(String.class))).thenReturn(Optional.empty());
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenReturn(new UsernamePasswordAuthenticationToken(loginDto.getEmailOrMobile(), loginDto.getPassword()));
        when(passwordEncoder.matches(any(String.class), any(String.class))).thenReturn(true);
        when(userRepository.save(any(User.class))).thenReturn(user);

        // Act
        User result = authenticationService.authenticate(loginDto);

        // Assert
        assertNotNull(result);
        assertEquals("user@test.com", result.getEmail());
        
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(userRepository).findByEmail("user@test.com");
    }

    @Test
    @DisplayName("Should throw exception when user not found during authentication")
    void testAuthenticateUser_UserNotFound() {
        // Arrange
        
        LoginUserDto loginDto = new LoginUserDto();
        loginDto.setEmailOrMobile("nonexistent@test.com");
        loginDto.setPassword("password123");
        
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenReturn(new UsernamePasswordAuthenticationToken(loginDto.getEmailOrMobile(), loginDto.getPassword()));
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(userRepository.findByMobileNumber(anyString())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(InvalidCredentialsException.class, () -> {
            authenticationService.authenticate(loginDto);
        });
        
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(userRepository).findByEmail(loginDto.getEmailOrMobile());
    }

    @Test
    @DisplayName("Should throw exception when authentication fails")
    void testAuthenticateUser_BadCredentials() {
        // Arrange
        
        LoginUserDto loginDto = new LoginUserDto();
        loginDto.setEmailOrMobile("user@test.com");
        loginDto.setPassword("wrongpassword");
        
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenThrow(new BadCredentialsException("Bad credentials"));

        // Act & Assert
        assertThrows(BadCredentialsException.class, () -> {
            authenticationService.authenticate(loginDto);
        });
        
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(userRepository, never()).findByEmail(anyString());
    }
}