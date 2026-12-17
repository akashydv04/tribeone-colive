// UserController.java
package com.keshavnest.keshavnest.controller;

import com.keshavnest.keshavnest.controller.banking.BankingService;
import com.keshavnest.keshavnest.exception.UserNotFoundException;
import com.keshavnest.keshavnest.model.ImageUrlRequest;
import com.keshavnest.keshavnest.model.UpdateUserProfileDto;
import com.keshavnest.keshavnest.model.User;
import com.keshavnest.keshavnest.model.UserProfileDto;
import com.keshavnest.keshavnest.model.banking.BankDetailsResponse;
import com.keshavnest.keshavnest.model.userinfo.UserInfo;
import com.keshavnest.keshavnest.repository.UserRepository;
import com.keshavnest.keshavnest.service.UserService;
import com.keshavnest.keshavnest.util.Utils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "User Management", description = "User profile and account management endpoints")
@RestController
@RequestMapping("/api/users")
public class UserController {

  @Autowired private UserService userService;
  @Autowired private UserRepository userRepository;

  @Autowired private BankingService bankingService;

    /**
     * Updates general user profile details (Name, Email, Mobile Number).
     * @param userId The ID of the user whose profile is being updated.
     * @param updateProfileDto DTO containing the new profile information.
     * @return ResponseEntity containing the updated UserProfileDto or an error status.
     */
    @Operation(summary = "Update Profile", description = "Updates general details like name, email, and mobile number.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Successfully updated profile"),
        @ApiResponse(responseCode = "400", description = "Invalid input or resource not found")
    })
    public ResponseEntity<UserProfileDto> updateProfile(@PathVariable Long userId, @RequestBody UpdateUserProfileDto updateProfileDto) {
        if (updateProfileDto == null) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        }
        try {
            // Delegate the logic to the service layer
            UserProfileDto updatedProfile = userService.updateProfile(userId, updateProfileDto);
            return new ResponseEntity<>(updatedProfile, HttpStatus.OK);
        } catch (UserNotFoundException e) {
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            // Log the exception in a real application
            System.err.println("Error updating profile for user ID " + userId + ": " + e.getMessage());
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

  @Operation(summary = "Register user", description = "Register a new user in the system")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "User registered successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid user data or user already exists")
      })
  @PostMapping("/register")
  public ResponseEntity<String> registerUser(@RequestBody User user) {
    if (user.getName() == null || user.getName().isEmpty()) {
      return new ResponseEntity<>("Username should not be null or empty.", HttpStatus.BAD_REQUEST);
    }
    if ((user.getEmail() == null || user.getEmail().isEmpty())
        && (user.getMobileNumber() == null || user.getMobileNumber().isEmpty())) {
      return new ResponseEntity<>(
          "Email or Mobile number should not be both null or empty.", HttpStatus.BAD_REQUEST);
    }
    if (user.getEmail() != null
        && !user.getEmail().isEmpty()
        && userService.isEmailOrMobileTaken(user.getEmail(), null)) {
      return new ResponseEntity<>(
          user.getEmail() + " is already registered", HttpStatus.BAD_REQUEST);
    } else {
      if (user.getEmail() != null && user.getEmail().isEmpty()) {
        user.setEmail(null);
      }
    }
    if (user.getMobileNumber() != null
        && !user.getMobileNumber().isEmpty()
        && userService.isEmailOrMobileTaken(null, user.getMobileNumber())) {
      return new ResponseEntity<>(
          user.getMobileNumber() + " is already registered", HttpStatus.BAD_REQUEST);
    } else {
      if (user.getMobileNumber() != null && user.getMobileNumber().isEmpty()) {
        user.setMobileNumber(null);
      }
    }
    user.setNewUser(true);
    User savedUser = userService.saveUser(user);
    return new ResponseEntity<>(
        savedUser.getName() + " registered successfully", HttpStatus.CREATED);
  }

  @Operation(summary = "Get all users", description = "Retrieve list of all users")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "Users retrieved successfully",
            content =
                @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = User.class)))
      })
  @GetMapping
  public ResponseEntity<List<User>> getAllUsers() {
    List<User> users = userService.getAllUsers();
    return new ResponseEntity<>(users, HttpStatus.OK);
  }

  @Operation(summary = "Get user by ID", description = "Retrieve a specific user by their ID")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "User found",
            content =
                @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = User.class))),
        @ApiResponse(responseCode = "404", description = "User not found")
      })
  @GetMapping("/{id}")
  public ResponseEntity<User> getUserById(@PathVariable Long id) {
    Optional<User> user = userService.getUserById(id);
    return user.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
  }

  @Operation(
      summary = "Get current user info",
      description = "Retrieve information for the currently authenticated user")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "User info retrieved successfully",
            content =
                @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = UserInfo.class))),
        @ApiResponse(responseCode = "404", description = "User not found")
      })
  @GetMapping("/userInfo")
  public ResponseEntity<UserInfo> getUserInfo() {
    User user = Utils.getCurrentAuthenticatedUser(userRepository);
    BankDetailsResponse bankDetailsResponse = bankingService.getBankDetailsForCurrentUser();
    UserInfo userInfo = new UserInfo(user);
    if (bankDetailsResponse.getBankDetails() != null) {
      userInfo.setBankDetails(bankDetailsResponse.getBankDetails());
    }
    return ResponseEntity.ok(userInfo);
  }

  @PutMapping("/{id}")
  public ResponseEntity<User> updateUser(@PathVariable Long id, @RequestBody User user) {
    userService
        .getUserById(id)
        .orElseThrow(() -> new UserNotFoundException("User not found with id " + id));
    user.setId(id);
    User updatedUser = userService.saveUser(user);
    return new ResponseEntity<>(updatedUser, HttpStatus.OK);
  }

  @org.springframework.security.access.prepost.PreAuthorize("hasRole('APP_ADMIN')")
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
    userService
        .getUserById(id)
        .orElseThrow(() -> new UserNotFoundException("User not found with id " + id));
    userService.deleteUser(id);
    return new ResponseEntity<>(HttpStatus.NO_CONTENT);
  }

  @PutMapping("/profile")
  public ResponseEntity<User> updateUserProfile(
      @RequestBody UpdateUserProfileDto updateUserProfileDto) {
    User updatedUser = userService.updateUserProfile(updateUserProfileDto);
    return new ResponseEntity<>(updatedUser, HttpStatus.OK);
  }

  @GetMapping("/user_profile")
  public ResponseEntity<UserProfileDto> getProfile() {

    // Load the user profile
    UserProfileDto userProfile = userService.getUserProfile();

    return ResponseEntity.ok(userProfile);
  }

  // upload api for user profile picture update
  @PutMapping("/upload")
  public ResponseEntity<UserInfo> uploadProfileImage(@RequestBody ImageUrlRequest imageUrlRequest) {
    UserInfo userInfo = userService.uploadImage(imageUrlRequest.getImageUrl());
    return ResponseEntity.ok(userInfo);
  }
}
