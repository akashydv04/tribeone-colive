package com.tribe.onecolive.controller;

import com.tribe.onecolive.model.User;
import com.tribe.onecolive.repository.UserRepository;
import com.tribe.onecolive.util.Utils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Generic media upload endpoint (e.g., for chat messages, posts, etc.)
 * Stores uploaded file as BLOB in MySQL database for the current authenticated user
 * Example: POST /api/media-upload with multipart file
 */
@RestController
@RequestMapping("/api")
public class MediaController {

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/media-upload")
    public ResponseEntity<Map<String, String>> uploadMedia(@RequestParam("file") MultipartFile file) {
        try {
            // Get current authenticated user
            User user = Utils.getCurrentAuthenticatedUser(userRepository);

            // Convert MultipartFile to byte[] and store as BLOB in MySQL
            byte[] fileBytes = file.getBytes();
            user.setProfileImage(fileBytes);
            userRepository.save(user);

            Map<String, String> response = new HashMap<>();
            response.put("url", "/api/files/profiles/user/" + user.getId());
            response.put("message", "Media uploaded successfully");
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to upload media: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }
}