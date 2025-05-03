package com.tribe.onecolive.service;

import java.util.Optional;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.tribe.onecolive.exception.InvalidCredentialsException;
import com.tribe.onecolive.exception.UserAlreadyExistsException;
import com.tribe.onecolive.exception.UserNotFoundException;
import com.tribe.onecolive.model.LoginUserDto;
import com.tribe.onecolive.model.PasswordChangeDto;
import com.tribe.onecolive.model.RegisterUserDto;
import com.tribe.onecolive.model.Role;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.model.UserProfileDto;
import com.tribe.onecolive.repository.UserRepository;

@Service
public class AuthenticationService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    public AuthenticationService(
        UserRepository userRepository,
        AuthenticationManager authenticationManager,
        PasswordEncoder passwordEncoder
    ) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User signup(RegisterUserDto input) {
        if (userRepository.findByEmail(input.getEmail()).isPresent() || 
            userRepository.findByMobileNumber(input.getMobileNumber()).isPresent()) {
            throw new UserAlreadyExistsException("Email or mobile number already registered");
        }
        if(input.getPassword() != null && input.getPassword().isBlank()){
            throw new IllegalArgumentException("Password should not be null or empty.");
        }
        
        User user = new User();
        user.setName(input.getFullName());
        user.setEmail(input.getEmail());
        user.setMobileNumber(input.getMobileNumber()); // Set mobile number
        user.setRoles(input.getRoles()); // Set roles, if any
        user.setPassword(passwordEncoder.encode(input.getPassword()));
        user.setDateOfOnboarding(input.getDateOfOnboarding());

        return userRepository.save(user);
    }

    public User authenticate(LoginUserDto input) {
        String emailOrMobile = input.getEmailOrMobile();
        // Authenticate the user with the provided credentials
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                emailOrMobile,
                input.getPassword()
            )
        );
    
        // Find user by either email or mobile number
        User user = userRepository.findByEmail(emailOrMobile)
                .orElseGet(() -> userRepository.findByMobileNumber(emailOrMobile)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid credentials")));
    
                if(input.getPassword() != null && input.getPassword().isBlank()){
                    throw new IllegalArgumentException("Password should not be null or empty.");
                }
        // Check if the provided password matches the stored password
        if (passwordEncoder.matches(input.getPassword(), user.getPassword())) {
            boolean isRoleMatches = false;
            if(input.getRole() == null ){
                isRoleMatches = true; // If role is not provided, consider it as valid authentication
            }
            else{
                if(user.getRoles() != null){
                    for(Role role : user.getRoles()){
                        if(role.name().equals(input.getRole())){
                            isRoleMatches = true;
                        }
                    }
                }
            }
            if(!isRoleMatches){
                throw new InvalidCredentialsException("Invalid role");
            }
            // Update user role and save if authentication is successful
            user.setLoggedInRole(input.getRole()); // Save the role
            userRepository.save(user); // Save user with updated role
            return user;
        } else {
            throw new InvalidCredentialsException("Invalid credentials");
        }
    }
    

    public void changePassword(PasswordChangeDto passwordChangeDto) {
        User user = userRepository.findByEmail(passwordChangeDto.getEmail())
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        if (!passwordEncoder.matches(passwordChangeDto.getOldPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Old password is incorrect");
        }

        if (!passwordChangeDto.getNewPassword().equals(passwordChangeDto.getRepeatNewPassword())) {
            throw new InvalidCredentialsException("New passwords do not match");
        }

        user.setPassword(passwordEncoder.encode(passwordChangeDto.getNewPassword()));
        userRepository.save(user);
    }

    // Load user by email or mobile number
    public UserDetails loadUserByUsername(String username) {
        Optional<User> user = userRepository.findByEmail(username);

        if (user.isEmpty()) {
            user = userRepository.findByMobileNumber(username);
        }

        if (user.isEmpty()) {
            throw new UsernameNotFoundException("User not found with email or mobile number: " + username);
        }

        return user.get(); // Return user details
    }

    // Get logged-in role based on email or mobile number
    public String getLoggedInRole(String username) {
        Optional<User> user = userRepository.findByEmail(username);

        if (user.isEmpty()) {
            user = userRepository.findByMobileNumber(username);
        }

        if (user.isEmpty()) {
            throw new UsernameNotFoundException("User not found with email or mobile number: " + username);
        }

        return user.get().getLoggedInRole(); // Return the role for the user
    }

    public UserProfileDto getUserProfile(String username) {
        // Try to find user by email first, then by mobile number
        User user = userRepository.findByEmail(username)
                        .or(() -> userRepository.findByMobileNumber(username))
                        .orElseThrow(() -> new RuntimeException("User not found"));
    
        // Map the User entity to UserProfileDto
        return new UserProfileDto(
                    user.getId(),
                    user.getName(),        // Assuming user.getName() returns the full name
                    user.getNickname(),    // Assuming there's a field for nickname in the User entity
                    user.getDateOfBirth(), // Assuming user.getDateOfBirth() returns a Date object
                    user.getEmail(),
                    user.getMobileNumber(),
                    user.getGender(),      // Assuming user.getGender() returns gender
                    user.getLoggedInRole(), // Assuming user.getLoggedInRole() returns the role
                    user.getProfileImage()
                );

    }
    

}

