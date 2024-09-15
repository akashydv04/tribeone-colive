package com.tribe.onecolive.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tribe.onecolive.model.GoogleLoginDto;
import com.tribe.onecolive.model.LoginResponse;
import com.tribe.onecolive.model.LoginUserDto;
import com.tribe.onecolive.model.PasswordChangeDto;
import com.tribe.onecolive.model.PasswordResetDto;
import com.tribe.onecolive.model.PasswordResetRequestDto;
import com.tribe.onecolive.model.RegisterUserDto;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.service.AuthenticationService;
import com.tribe.onecolive.service.FirebaseAuthService;
import com.tribe.onecolive.service.JwtService;
import com.tribe.onecolive.service.PasswordResetService;

@RequestMapping("api/auth")
@RestController
public class AuthenticationController {
    private final JwtService jwtService;
    
    private final AuthenticationService authenticationService;
    @Autowired
    private FirebaseAuthService firebaseAuthService;

    public AuthenticationController(JwtService jwtService, AuthenticationService authenticationService, PasswordResetService passwordResetService) {
        this.jwtService = jwtService;
        this.authenticationService = authenticationService;
        this.passwordResetService = passwordResetService; // not needed for this controller method
    }

    @PostMapping("/signup")
    public ResponseEntity<User> register(@RequestBody RegisterUserDto registerUserDto) {
        User registeredUser = authenticationService.signup(registerUserDto);

        return ResponseEntity.ok(registeredUser);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> authenticate(@RequestBody LoginUserDto loginUserDto) {
        User authenticatedUser = authenticationService.authenticate(loginUserDto);

        String jwtToken = jwtService.generateToken(authenticatedUser);

        LoginResponse loginResponse = new LoginResponse();
        loginResponse.setToken(jwtToken);
        loginResponse.setExpiresIn(jwtService.getExpirationTime());
        loginResponse.setRole(authenticatedUser.getLoggedInRole()); 
        loginResponse.setNewUser(authenticatedUser.isNewUser()); 

        return ResponseEntity.ok(loginResponse);
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout() {
        return ResponseEntity.ok("Logout successful. Please discard the token.");
    }

    //reset password
    private final PasswordResetService passwordResetService;


    @PostMapping("/reset-password/request")
    public ResponseEntity<String> requestPasswordReset(@RequestBody PasswordResetRequestDto requestDto) {
        passwordResetService.requestPasswordReset(requestDto.getEmail());
        return ResponseEntity.ok("Password reset OTP sent to your email.");
    }

    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(@RequestBody PasswordResetDto resetDto) {
        passwordResetService.resetPassword(resetDto.getEmail(), resetDto.getOtp(), resetDto.getNewPassword());
        return ResponseEntity.ok("Password reset successful.");
    }

    @PostMapping("/change-password")
    public ResponseEntity<String> changePassword(@RequestBody PasswordChangeDto passwordChangeDto) {
        authenticationService.changePassword(passwordChangeDto);
        return ResponseEntity.ok("Password changed successfully.");
    }

    @PostMapping("/google-signup")
    public ResponseEntity<User> googleSignup(@RequestBody GoogleLoginDto googleLoginDto) {
        try {
            // Authenticate user using Google token and sign them up
            User user = firebaseAuthService.signUpWithGoogle(googleLoginDto);
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null); // Return bad request on error
        }
    }

    @PostMapping("/google-login")
    public ResponseEntity<LoginResponse> googleLogin(@RequestBody GoogleLoginDto googleLoginDto) {
        // Authenticate and sign up with Google
        User user = firebaseAuthService.signInWithGoogle(googleLoginDto);
        String jwtToken = jwtService.generateToken(user);
        // Create the response
        LoginResponse loginResponse = new LoginResponse();
        loginResponse.setToken(jwtToken);
        loginResponse.setExpiresIn(jwtService.getExpirationTime());
        loginResponse.setRole(user.getLoggedInRole());
        loginResponse.setNewUser(user.isNewUser());

        return ResponseEntity.ok(loginResponse);
    }
}