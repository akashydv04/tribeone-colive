package com.keshavnest.keshavnest.controller.auth;

import com.keshavnest.keshavnest.model.*;
import com.keshavnest.keshavnest.service.AuthenticationService;
import com.keshavnest.keshavnest.service.FirebaseAuthService;
import com.keshavnest.keshavnest.service.JwtService;
import com.keshavnest.keshavnest.service.PasswordResetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Authentication", description = "Authentication and user management endpoints")
@RequestMapping("/api/auth")
@RestController
public class AuthenticationController {
  private final JwtService jwtService;
  private final AuthenticationService authenticationService;
  private final FirebaseAuthService firebaseAuthService;
  private final PasswordResetService passwordResetService;

  public AuthenticationController(
      JwtService jwtService,
      AuthenticationService authenticationService,
      FirebaseAuthService firebaseAuthService,
      PasswordResetService passwordResetService) {
    this.jwtService = jwtService;
    this.authenticationService = authenticationService;
    this.firebaseAuthService = firebaseAuthService;
    this.passwordResetService = passwordResetService;
  }

  // User Signup
  @Operation(
      summary = "Register a new user",
      description = "Create a new user account with email and password")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "User registered successfully",
            content =
                @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = User.class))),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "409", description = "User already exists")
      })
  @PostMapping("/signup")
  public ResponseEntity<User> register(@RequestBody RegisterUserDto registerUserDto) {
    User registeredUser = authenticationService.signup(registerUserDto);
    if (registeredUser == null) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
    }
    return ResponseEntity.ok(registeredUser);
  }

  // User Login - Generate both Access and Refresh Tokens
  @Operation(summary = "User login", description = "Authenticate user and return JWT token")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "Login successful",
            content =
                @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = LoginResponse.class))),
        @ApiResponse(responseCode = "401", description = "Invalid credentials"),
        @ApiResponse(responseCode = "400", description = "Invalid input data")
      })
  @PostMapping("/login")
  public ResponseEntity<LoginResponse> authenticate(@RequestBody LoginUserDto loginUserDto) {
    User authenticatedUser = authenticationService.authenticate(loginUserDto);

    // Generate both access and refresh tokens
    String accessToken = jwtService.generateToken(authenticatedUser);
    String refreshToken = jwtService.generateRefreshToken(authenticatedUser);

    // Return both tokens in the response
    LoginResponse loginResponse = new LoginResponse();
    loginResponse.setToken(accessToken);
    loginResponse.setRefreshToken(refreshToken);
    loginResponse.setExpiresIn(jwtService.getExpirationTime());
    loginResponse.setRole(loginUserDto.getRole());
    loginResponse.setNewUser(authenticatedUser.isNewUser());

    return ResponseEntity.ok(loginResponse);
  }

  @Operation(summary = "User logout", description = "Logout user (client should discard the token)")
  @ApiResponses(value = {@ApiResponse(responseCode = "200", description = "Logout successful")})
  @PostMapping("/logout")
  public ResponseEntity<String> logout() {
    return ResponseEntity.ok("Logout successful. Please discard the token.");
  }

  // Password reset functionality
  @PostMapping("/reset-password/request")
  public ResponseEntity<String> requestPasswordReset(
      @RequestBody PasswordResetRequestDto requestDto) {
    passwordResetService.requestPasswordReset(requestDto.getEmail());
    return ResponseEntity.ok("Password reset OTP sent to your email.");
  }

  @PostMapping("/reset-password")
  public ResponseEntity<CommonSuccessResponse> resetPassword(
      @RequestBody PasswordResetDto resetDto) {
    passwordResetService.resetPassword(
        resetDto.getEmail(), resetDto.getOtp(), resetDto.getNewPassword());
    CommonSuccessResponse response =
        new CommonSuccessResponse("Password reset successful.", 200, "Success");
    return ResponseEntity.ok(response);
  }

  @PostMapping("/change-password")
  public ResponseEntity<CommonSuccessResponse> changePassword(
      @RequestBody PasswordChangeDto passwordChangeDto) {
    authenticationService.changePassword(passwordChangeDto);
    CommonSuccessResponse response =
        new CommonSuccessResponse("Password changed successfully.", 200, "Success");
    return ResponseEntity.ok(response);
  }

  // Google signup
  @PostMapping("/google-signup")
  public ResponseEntity<User> googleSignup(@RequestBody GoogleLoginDto googleLoginDto) {
    try {
      User user = firebaseAuthService.signUpWithGoogle(googleLoginDto);
      return ResponseEntity.ok(user);
    } catch (Exception e) {
      return ResponseEntity.badRequest().body(null);
    }
  }

  // Google login
  @PostMapping("/google-login")
  public ResponseEntity<LoginResponse> googleLogin(@RequestBody GoogleLoginDto googleLoginDto) {
    User user = firebaseAuthService.signInWithGoogle(googleLoginDto);
    String accessToken = jwtService.generateToken(user);
    String refreshToken = jwtService.generateRefreshToken(user);

    LoginResponse loginResponse = new LoginResponse();
    loginResponse.setToken(accessToken);
    loginResponse.setRefreshToken(refreshToken);
    loginResponse.setExpiresIn(jwtService.getExpirationTime());
    loginResponse.setRole(user.getLoggedInRole());
    loginResponse.setNewUser(user.isNewUser());

    return ResponseEntity.ok(loginResponse);
  }

  // Refresh token endpoint
  @PostMapping("/refresh-token")
  public ResponseEntity<?> refreshToken(@RequestBody TokenRefreshRequest tokenRefreshRequest) {
    if (tokenRefreshRequest == null
        || tokenRefreshRequest.getRefreshToken() == null
        || tokenRefreshRequest.getRefreshToken().isBlank()) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
          .body(new ErrorResponse(
              "Invalid refresh token",
              "A refresh token is required.",
              "INVALID_REFRESH_TOKEN",
              HttpStatus.UNAUTHORIZED.value()));
    }

    String refreshToken = tokenRefreshRequest.getRefreshToken();

    try {
      // Validate refresh token
      if (jwtService.isTokenExpired(refreshToken)) {
        ErrorResponse errorResponse =
            new ErrorResponse(
                "Session expired",
                "Your session has expired. Please log in again.",
                "TOKEN_EXPIRED",
                HttpStatus.UNAUTHORIZED.value());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
      }

      String username = jwtService.extractUsername(refreshToken);
      UserDetails userDetails = authenticationService.loadUserByUsername(username);

      if (!jwtService.isTokenValid(refreshToken, userDetails)) {
        ErrorResponse errorResponse =
            new ErrorResponse(
                "Invalid token",
                "The refresh token is invalid or has been revoked.",
                "INVALID_TOKEN",
                HttpStatus.UNAUTHORIZED.value());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
      }

      // Generate a new access token
      String newAccessToken = jwtService.generateToken(userDetails);

      // Create the response
      LoginResponse loginResponse = new LoginResponse();
      loginResponse.setToken(newAccessToken);
      loginResponse.setRefreshToken(jwtService.generateRefreshToken(userDetails));
      loginResponse.setExpiresIn(jwtService.getExpirationTime());
      loginResponse.setRole(authenticationService.getLoggedInRole(userDetails.getUsername()));

      return ResponseEntity.ok(loginResponse);
    } catch (Exception e) {
      ErrorResponse errorResponse =
          new ErrorResponse(
              "Authentication failed",
              "Unable to refresh token: " + e.getMessage(),
              "AUTHENTICATION_FAILED",
              HttpStatus.UNAUTHORIZED.value());
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
    }
  }

  @PostMapping("/validate-token")
  public ResponseEntity<ValidateTokenResponse> validateToken(
      @RequestBody TokenRefreshRequest token) {
    // Check if the token is null or empty
    if (token == null || token.getRefreshToken().isEmpty()) {
      return ResponseEntity.ok(new ValidateTokenResponse(false, null, "Token is required"));
    }

    String username;
    try {
      // Extract username from the token
      username = jwtService.extractUsername(token.getRefreshToken());
    } catch (Exception e) {
      return ResponseEntity.ok(
          new ValidateTokenResponse(false, token.getRefreshToken(), "Invalid token"));
    }

    // If username extraction fails, return Unauthorized response
    if (username == null) {
      return ResponseEntity.ok(
          new ValidateTokenResponse(false, token.getRefreshToken(), "Username extraction failed"));
    }

    // Load user details
    UserDetails userDetails = authenticationService.loadUserByUsername(username);
    if (userDetails == null) {
      return ResponseEntity.ok(
          new ValidateTokenResponse(false, token.getRefreshToken(), "User not found"));
    }

    // Validate token
    boolean isValid = jwtService.isTokenValid(token.getRefreshToken(), userDetails);
    String message = "";

    if (!isValid) {
      message = "Invalid token";
      return ResponseEntity.ok(new ValidateTokenResponse(false, token.getRefreshToken(), message));
    } else if (jwtService.isTokenExpired(token.getRefreshToken())) {
      message = "Token expired";
      return ResponseEntity.ok(new ValidateTokenResponse(false, token.getRefreshToken(), message));
    } else {
      message = "Token is valid and not expired";
      return ResponseEntity.ok(new ValidateTokenResponse(true, token.getRefreshToken(), message));
    }
  }
}
