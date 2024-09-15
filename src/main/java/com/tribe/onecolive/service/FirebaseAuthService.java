package com.tribe.onecolive.service;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import com.tribe.onecolive.exception.NewUserNotAllowedException;
import com.tribe.onecolive.model.GoogleLoginDto;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class FirebaseAuthService {

    @Autowired
    private UserRepository userRepository;

    public User signInWithGoogle(GoogleLoginDto googleLoginDto) {
        // Verify the Google ID Token with Firebase
        FirebaseToken decodedToken;
        try {
            decodedToken = FirebaseAuth.getInstance().verifyIdToken(googleLoginDto.getIdToken());

            // Extract user information from the token
            String email = decodedToken.getEmail();

            // Check if the user already exists
            Optional<User> existingUser = userRepository.findByEmail(email);
            if (existingUser.isPresent()) {
                existingUser.get().setNewUser(false); // User exists, no need for new registration
                return existingUser.get();
            } else {
                // If the user does not exist, throw an error instead of registering
                throw new NewUserNotAllowedException("New user registration via Google login is not allowed.");
            }
        } catch (FirebaseAuthException e) {
            throw new RuntimeException("Google ID Token verification failed: " + e.getMessage());
        }
    }

    public User signUpWithGoogle(GoogleLoginDto googleLoginDto) {
        // Verify the Google ID Token with Firebase
        FirebaseToken decodedToken;
        // If user does not exist, create a new user
        User newUser = new User();
        try {
            decodedToken = FirebaseAuth.getInstance().verifyIdToken(googleLoginDto.getIdToken());
            // Extract user information from the token
        String email = decodedToken.getEmail();
        String fullName = decodedToken.getName();
        String uid = decodedToken.getUid();

        // Check if the user already exists
        Optional<User> existingUser = userRepository.findByEmail(email);
        if (existingUser.isPresent()) {
            existingUser.get().setNewUser(false);
            return existingUser.get(); // If user already exists, return the user
        }

        
        newUser.setEmail(email);
        newUser.setName(fullName);
        newUser.setFirebaseUid(uid);
        newUser.setNewUser(true); // Set newUser flag to true
        newUser.setPassword("password");
        
        // You can also set other fields as needed
        newUser.setLoggedInRole(googleLoginDto.getRole()); // Set default role

        } catch (FirebaseAuthException e) {
            throw new RuntimeException(e.getMessage());
        }
        return userRepository.save(newUser);
    }
}
