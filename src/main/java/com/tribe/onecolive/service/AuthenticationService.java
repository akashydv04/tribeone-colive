package com.tribe.onecolive.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.tribe.onecolive.exception.InvalidCredentialsException;
import com.tribe.onecolive.exception.UserAlreadyExistsException;
import com.tribe.onecolive.exception.UserNotFoundException;
import com.tribe.onecolive.model.LoginUserDto;
import com.tribe.onecolive.model.PasswordChangeDto;
import com.tribe.onecolive.model.RegisterUserDto;
import com.tribe.onecolive.model.User;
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
        
        User user = new User();
        user.setName(input.getFullName());
        user.setEmail(input.getEmail());
        user.setMobileNumber(input.getMobileNumber()); // Set mobile number
        user.setRoles(input.getRoles()); // Set roles, if any
        user.setPassword(passwordEncoder.encode(input.getPassword()));

        return userRepository.save(user);
    }

    public User authenticate(LoginUserDto input) {
        String emailOrMobile = input.getEmailOrMobile();
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                emailOrMobile,
                input.getPassword()
            )
        );

        return userRepository.findByEmail(emailOrMobile)
                .or(() -> userRepository.findByMobileNumber(emailOrMobile))
                .orElseThrow(() -> new InvalidCredentialsException("Invalid credentials"));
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
}

