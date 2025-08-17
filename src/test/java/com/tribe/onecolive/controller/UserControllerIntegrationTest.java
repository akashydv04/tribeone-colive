package com.tribe.onecolive.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tribe.onecolive.BaseTest;
import com.tribe.onecolive.controller.banking.BankingService;
import com.tribe.onecolive.model.*;
import com.tribe.onecolive.model.banking.BankDetailsResponse;
import com.tribe.onecolive.model.userinfo.UserInfo;
import com.tribe.onecolive.repository.UserRepository;
import com.tribe.onecolive.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doNothing;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class UserControllerIntegrationTest extends BaseTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @MockBean
    private UserService userService;

    @MockBean
    private BankingService bankingService;

    @MockBean
    private UserRepository userRepository;

    private MockMvc mockMvc;
    private User testUser;
    private UpdateUserProfileDto updateProfileDto;
    private ImageUrlRequest imageUrlRequest;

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
        testUser.setNickname("TestNick");
        testUser.setGender("Male");
        testUser.setDateOfBirth("1990-01-01");
        
        updateProfileDto = new UpdateUserProfileDto();
        updateProfileDto.setFullName("Updated User");
        updateProfileDto.setEmail("updated@example.com");
        updateProfileDto.setMobileNumber("9876543210");
        updateProfileDto.setNickname("UpdatedNick");
        updateProfileDto.setGender("Female");
        updateProfileDto.setDateOfBirth("1995-05-05");
        
        imageUrlRequest = new ImageUrlRequest();
        imageUrlRequest.setImageUrl("https://example.com/profile.jpg");
    }

    @Test
    void testRegisterUser_Success() throws Exception {
        User newUser = new User();
        newUser.setName("New User");
        newUser.setEmail("new@example.com");
        newUser.setMobileNumber("5555555555");
        newUser.setPassword("password123");

        when(userService.isEmailOrMobileTaken(anyString(), any())).thenReturn(false);
        when(userService.saveUser(any(User.class))).thenReturn(testUser);

        mockMvc.perform(post("/api/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newUser)))
                .andExpect(status().isCreated())
                .andExpect(content().string("Test User registered successfully"));
    }

    @Test
    void testRegisterUser_EmptyName() throws Exception {
        User newUser = new User();
        newUser.setName("");
        newUser.setEmail("new@example.com");
        newUser.setMobileNumber("5555555555");

        mockMvc.perform(post("/api/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newUser)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Username should not be null or empty."));
    }

    @Test
    void testRegisterUser_EmptyEmailAndMobile() throws Exception {
        User newUser = new User();
        newUser.setName("New User");
        newUser.setEmail("");
        newUser.setMobileNumber("");

        mockMvc.perform(post("/api/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newUser)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Email or Mobile number should not be both null or empty."));
    }

    @Test
    void testRegisterUser_EmailAlreadyExists() throws Exception {
        User newUser = new User();
        newUser.setName("New User");
        newUser.setEmail("existing@example.com");
        newUser.setMobileNumber("5555555555");

        when(userService.isEmailOrMobileTaken("existing@example.com", null)).thenReturn(true);

        mockMvc.perform(post("/api/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newUser)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("existing@example.com is already registered"));
    }

    @Test
    void testRegisterUser_MobileAlreadyExists() throws Exception {
        User newUser = new User();
        newUser.setName("New User");
        newUser.setEmail("new@example.com");
        newUser.setMobileNumber("1111111111");

        when(userService.isEmailOrMobileTaken("new@example.com", null)).thenReturn(false);
        when(userService.isEmailOrMobileTaken(null, "1111111111")).thenReturn(true);

        mockMvc.perform(post("/api/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newUser)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("1111111111 is already registered"));
    }

    @Test
    void testGetAllUsers_Success() throws Exception {
        User user2 = new User();
        user2.setId(2L);
        user2.setEmail("user2@example.com");
        user2.setName("User Two");
        
        List<User> users = Arrays.asList(testUser, user2);
        when(userService.getAllUsers()).thenReturn(users);

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].email").value("test@example.com"))
                .andExpect(jsonPath("$[1].email").value("user2@example.com"));
    }

    @Test
    void testGetUserById_Success() throws Exception {
        when(userService.getUserById(1L)).thenReturn(Optional.of(testUser));

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("test@example.com"))
                .andExpect(jsonPath("$.name").value("Test User"));
    }

    @Test
    void testGetUserById_NotFound() throws Exception {
        when(userService.getUserById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/users/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetUserInfo_Success() throws Exception {
        UserInfo userInfo = new UserInfo(testUser);
        BankDetailsResponse.BankDetails bankDetails = new BankDetailsResponse.BankDetails("Test Bank", "1234567890", "TEST0001");
        BankDetailsResponse bankResponse = new BankDetailsResponse(200, "OK", "Success", bankDetails);
        
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(bankingService.getBankDetailsForCurrentUser()).thenReturn(bankResponse);

        mockMvc.perform(get("/api/users/userInfo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("test@example.com"))
                .andExpect(jsonPath("$.name").value("Test User"));
    }

    @Test
    void testUpdateUser_Success() throws Exception {
        User updatedUser = new User();
        updatedUser.setId(1L);
        updatedUser.setEmail("updated@example.com");
        updatedUser.setName("Updated User");

        when(userService.getUserById(1L)).thenReturn(Optional.of(testUser));
        when(userService.saveUser(any(User.class))).thenReturn(updatedUser);

        mockMvc.perform(put("/api/users/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedUser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("updated@example.com"))
                .andExpect(jsonPath("$.name").value("Updated User"));
    }

    @Test
    void testUpdateUser_NotFound() throws Exception {
        User updatedUser = new User();
        updatedUser.setEmail("updated@example.com");
        updatedUser.setName("Updated User");

        when(userService.getUserById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/users/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedUser)))
                .andExpect(status().isNotFound());
    }

    @Test
    void testDeleteUser_Success() throws Exception {
        when(userService.getUserById(1L)).thenReturn(Optional.of(testUser));
        doNothing().when(userService).deleteUser(1L);

        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void testDeleteUser_NotFound() throws Exception {
        when(userService.getUserById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(delete("/api/users/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testUpdateUserProfile_Success() throws Exception {
        User updatedUser = new User();
        updatedUser.setId(1L);
        updatedUser.setEmail("updated@example.com");
        updatedUser.setName("Updated User");

        when(userService.updateUserProfile(any(UpdateUserProfileDto.class))).thenReturn(updatedUser);

        mockMvc.perform(put("/api/users/profile")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateProfileDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("updated@example.com"))
                .andExpect(jsonPath("$.name").value("Updated User"));
    }

    @Test
    void testGetProfile_Success() throws Exception {
        UserProfileDto profileDto = new UserProfileDto(1L, "Test User", "TestNick", "1990-01-01", "test@example.com", "1234567890", "Male", "TENANT", "profile.jpg");

        when(userService.getUserProfile()).thenReturn(profileDto);

        mockMvc.perform(get("/api/users/user_profile"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.fullName").value("Test User"))
                .andExpect(jsonPath("$.email").value("test@example.com"))
                .andExpect(jsonPath("$.role").value("TENANT"));
    }

    @Test
    void testUploadProfileImage_Success() throws Exception {
        UserInfo userInfo = new UserInfo(testUser);
        userInfo.setProfileImage("https://example.com/profile.jpg");

        when(userService.uploadImage(anyString())).thenReturn(userInfo);

        mockMvc.perform(put("/api/users/upload")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(imageUrlRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("test@example.com"))
                .andExpect(jsonPath("$.profileImage").value("https://example.com/profile.jpg"));
    }
}