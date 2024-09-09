package com.tribe.onecolive.service;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseToken;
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

    public User signUpWithGoogle(GoogleLoginDto googleLoginDto) throws Exception {
        // Verify the Google ID Token with Firebase
        FirebaseToken decodedToken = FirebaseAuth.getInstance().verifyIdToken(googleLoginDto.getIdToken());

        // Extract user information from the token
        String email = decodedToken.getEmail();
        String fullName = decodedToken.getName();
        String uid = decodedToken.getUid();

        // Check if the user already exists
        Optional<User> existingUser = userRepository.findByEmail(email);
        if (existingUser.isPresent()) {
            return existingUser.get(); // If user already exists, return the user
        }

        // If user does not exist, create a new user
        User newUser = new User();
        newUser.setEmail(email);
        newUser.setName(fullName);
        newUser.setFirebaseUid(uid);
        newUser.setPassword("password");
        
        // You can also set other fields as needed
        newUser.setLoggedInRole("USER"); // Set default role

        return userRepository.save(newUser);
    }
}
