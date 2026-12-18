package com.tribe.onecolive.controller;

import com.tribe.onecolive.controller.property.PropertyImageRepository;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.model.property.PropertyImage;
import com.tribe.onecolive.repository.UserRepository;
import com.tribe.onecolive.util.Utils;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * Generic media upload endpoint (e.g., for property images, chat messages, posts, etc.)
 * Stores uploaded file as BLOB in MySQL database (property_images table) and returns a unique URL.
 * Example: POST /api/media-upload with multipart file
 */
@RestController
@RequestMapping("/api")
public class MediaController {

  @Autowired private UserRepository userRepository;

  @Autowired private PropertyImageRepository propertyImageRepository;

  @PostMapping("/media-upload")
  public ResponseEntity<Map<String, String>> uploadMedia(@RequestParam("file") MultipartFile file) {
    try {
      // Get current authenticated user
      User user = Utils.getCurrentAuthenticatedUser(userRepository);

      if (file == null || file.isEmpty()) {
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("error", "File cannot be empty");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
      }

      // Convert MultipartFile to byte[] and store as BLOB in MySQL
      byte[] fileBytes = file.getBytes();
      String contentType = file.getContentType();
      if (contentType == null
          || contentType.isBlank()
          || MediaType.APPLICATION_OCTET_STREAM_VALUE.equalsIgnoreCase(contentType)) {
        contentType = Utils.detectImageContentType(fileBytes);
      }

      PropertyImage propertyImage = new PropertyImage(fileBytes, contentType, null, user.getId());
      PropertyImage savedImage = propertyImageRepository.save(propertyImage);

      Map<String, String> response = new HashMap<>();
      response.put("url", "/api/files/properties/image/" + savedImage.getId());
      response.put("imageId", String.valueOf(savedImage.getId()));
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