package com.tribe.onecolive.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tribe.onecolive.BaseTest;
import com.tribe.onecolive.model.*;
import com.tribe.onecolive.repository.UserRepository;
import com.tribe.onecolive.service.AuthenticationService;
import com.tribe.onecolive.service.JwtService;
import com.tribe.onecolive.service.PasswordResetService;
import com.tribe.onecolive.service.FirebaseAuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class AuthenticationControllerIntegrationTest extends BaseTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @MockBean
    private AuthenticationService authenticationService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private PasswordResetService passwordResetService;

    @MockBean
    private FirebaseAuthService firebaseAuthService;

    private MockMvc mockMvc;
    private User testUser;
    private RegisterUserDto registerDto;
    private LoginUserDto loginDto;

    @BeforeEach
    void setUpMockMvc() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        
        testUser = new User();
        testUser.setId(1L);
        testUser.setEmail("test@example.com");
        testUser.setName("Test User");
        testUser.setMobileNumber("1234567890");
        testUser.setRoles(Set.of(Role.TENANT));
        testUser.setNewUser(false);
        testUser.setLoggedInRole("TENANT");
        
        registerDto = new RegisterUserDto();
        registerDto.setEmail("test@example.com");
        registerDto.setPassword("password123");
        registerDto.setFullName("Test User");
        registerDto.setMobileNumber("1234567890");
        registerDto.setRoles(Set.of(Role.TENANT));
        
        loginDto = new LoginUserDto();
        loginDto.setEmailOrMobile("test@example.com");
        loginDto.setPassword("password123");
        loginDto.setRole("TENANT");
    }

    @Test
    void testRegisterUser_Success() throws Exception {
        when(authenticationService.signup(any(RegisterUserDto.class))).thenReturn(testUser);

        mockMvc.perform(post("/api/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("test@example.com"))
                .andExpect(jsonPath("$.name").value("Test User"));
    }

    @Test
    void testRegisterUser_BadRequest() throws Exception {
        when(authenticationService.signup(any(RegisterUserDto.class))).thenReturn(null);

        mockMvc.perform(post("/api/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerDto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testLogin_Success() throws Exception {
        when(authenticationService.authenticate(any(LoginUserDto.class))).thenReturn(testUser);
        when(jwtService.generateToken(any(User.class))).thenReturn("access-token");
        when(jwtService.generateRefreshToken(any(User.class))).thenReturn("refresh-token");
        when(jwtService.getExpirationTime()).thenReturn(3600L);

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("access-token"))
                .andExpect(jsonPath("$.refreshToken").value("refresh-token"))
                .andExpect(jsonPath("$.expiresIn").value(3600))
                .andExpect(jsonPath("$.role").value("TENANT"))
                .andExpect(jsonPath("$.newUser").value(false));
    }

    @Test
    void testLogout_Success() throws Exception {
        mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isOk())
                .andExpect(content().string("Logout successful. Please discard the token."));
    }

    @Test
    void testRequestPasswordReset_Success() throws Exception {
        PasswordResetRequestDto requestDto = new PasswordResetRequestDto();
        requestDto.setEmail("test@example.com");

        mockMvc.perform(post("/api/auth/reset-password/request")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isOk())
                .andExpect(content().string("Password reset OTP sent to your email."));
    }

    @Test
    void testResetPassword_Success() throws Exception {
        PasswordResetDto resetDto = new PasswordResetDto();
        resetDto.setEmail("test@example.com");
        resetDto.setOtp("123456");
        resetDto.setNewPassword("newPassword123");

        mockMvc.perform(post("/api/auth/reset-password")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(resetDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Password reset successful."))
                .andExpect(jsonPath("$.statusCode").value(200))
                .andExpect(jsonPath("$.status").value("Success"));
    }

    @Test
    void testChangePassword_Success() throws Exception {
        PasswordChangeDto changeDto = new PasswordChangeDto();
        changeDto.setEmail("test@example.com");
        changeDto.setOldPassword("oldPassword123");
        changeDto.setNewPassword("newPassword123");
        changeDto.setRepeatNewPassword("newPassword123");

        mockMvc.perform(post("/api/auth/change-password")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(changeDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Password changed successfully."))
                .andExpect(jsonPath("$.statusCode").value(200))
                .andExpect(jsonPath("$.status").value("Success"));
    }

    @Test
    void testGoogleSignup_Success() throws Exception {
        GoogleLoginDto googleDto = new GoogleLoginDto();
        googleDto.setIdToken("google-id-token");
        googleDto.setRole("TENANT");

        when(firebaseAuthService.signUpWithGoogle(any(GoogleLoginDto.class))).thenReturn(testUser);

        mockMvc.perform(post("/api/auth/google-signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(googleDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("test@example.com"))
                .andExpect(jsonPath("$.name").value("Test User"));
    }

    @Test
    void testGoogleSignup_BadRequest() throws Exception {
        GoogleLoginDto googleDto = new GoogleLoginDto();
        googleDto.setIdToken("invalid-token");
        googleDto.setRole("TENANT");

        when(firebaseAuthService.signUpWithGoogle(any(GoogleLoginDto.class))).thenThrow(new RuntimeException("Invalid token"));

        mockMvc.perform(post("/api/auth/google-signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(googleDto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testGoogleLogin_Success() throws Exception {
        GoogleLoginDto googleDto = new GoogleLoginDto();
        googleDto.setIdToken("google-id-token");
        googleDto.setRole("TENANT");

        when(firebaseAuthService.signInWithGoogle(any(GoogleLoginDto.class))).thenReturn(testUser);
        when(jwtService.generateToken(any(User.class))).thenReturn("access-token");
        when(jwtService.generateRefreshToken(any(User.class))).thenReturn("refresh-token");
        when(jwtService.getExpirationTime()).thenReturn(3600L);

        mockMvc.perform(post("/api/auth/google-login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(googleDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("access-token"))
                .andExpect(jsonPath("$.refreshToken").value("refresh-token"))
                .andExpect(jsonPath("$.expiresIn").value(3600))
                .andExpect(jsonPath("$.role").value("TENANT"))
                .andExpect(jsonPath("$.newUser").value(false));
    }

    @Test
    void testRefreshToken_Success() throws Exception {
        TokenRefreshRequest refreshRequest = new TokenRefreshRequest();
        refreshRequest.setRefreshToken("valid-refresh-token");

        UserDetails userDetails = org.springframework.security.core.userdetails.User.builder()
                .username("test@example.com")
                .password("password")
                .authorities("ROLE_TENANT")
                .build();

        when(jwtService.isTokenExpired(anyString())).thenReturn(false);
        when(jwtService.extractUsername(anyString())).thenReturn("test@example.com");
        when(authenticationService.loadUserByUsername(anyString())).thenReturn(userDetails);
        when(jwtService.isTokenValid(anyString(), any(UserDetails.class))).thenReturn(true);
        when(jwtService.generateToken(any(UserDetails.class))).thenReturn("new-access-token");
        when(jwtService.getExpirationTime()).thenReturn(3600L);
        when(authenticationService.getLoggedInRole(anyString())).thenReturn("TENANT");

        mockMvc.perform(post("/api/auth/refresh-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(refreshRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("new-access-token"))
                .andExpect(jsonPath("$.expiresIn").value(3600))
                .andExpect(jsonPath("$.role").value("TENANT"));
    }

    @Test
    void testRefreshToken_ExpiredToken() throws Exception {
        TokenRefreshRequest refreshRequest = new TokenRefreshRequest();
        refreshRequest.setRefreshToken("expired-refresh-token");

        when(jwtService.isTokenExpired(anyString())).thenReturn(true);

        mockMvc.perform(post("/api/auth/refresh-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(refreshRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testValidateToken_ValidToken() throws Exception {
        TokenRefreshRequest tokenRequest = new TokenRefreshRequest();
        tokenRequest.setRefreshToken("valid-token");

        UserDetails userDetails = org.springframework.security.core.userdetails.User.builder()
                .username("test@example.com")
                .password("password")
                .authorities("ROLE_TENANT")
                .build();

        when(jwtService.extractUsername(anyString())).thenReturn("test@example.com");
        when(authenticationService.loadUserByUsername(anyString())).thenReturn(userDetails);
        when(jwtService.isTokenValid(anyString(), any(UserDetails.class))).thenReturn(true);
        when(jwtService.isTokenExpired(anyString())).thenReturn(false);

        mockMvc.perform(post("/api/auth/validate-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(tokenRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(true))
                .andExpect(jsonPath("$.token").value("valid-token"))
                .andExpect(jsonPath("$.message").value("Token is valid and not expired"));
    }

    @Test
    void testValidateToken_InvalidToken() throws Exception {
        TokenRefreshRequest tokenRequest = new TokenRefreshRequest();
        tokenRequest.setRefreshToken("invalid-token");

        when(jwtService.extractUsername(anyString())).thenThrow(new RuntimeException("Invalid token"));

        mockMvc.perform(post("/api/auth/validate-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(tokenRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(false))
                .andExpect(jsonPath("$.token").value("invalid-token"))
                .andExpect(jsonPath("$.message").value("Invalid token"));
    }

    @Test
    void testValidateToken_EmptyToken() throws Exception {
        TokenRefreshRequest tokenRequest = new TokenRefreshRequest();
        tokenRequest.setRefreshToken("");

        mockMvc.perform(post("/api/auth/validate-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(tokenRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(false))
                .andExpect(jsonPath("$.message").value("Token is required"));
    }
}