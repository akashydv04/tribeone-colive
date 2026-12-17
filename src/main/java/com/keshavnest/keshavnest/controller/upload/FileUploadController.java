package com.keshavnest.keshavnest.controller.upload;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/upload")
public class FileUploadController {

  private static final String UPLOAD_DIR = "uploads/";

  @PostMapping
  public ResponseEntity<String> uploadFile(@RequestParam MultipartFile file) {
    if (file.isEmpty()) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Please select a file to upload.");
    }

    try {
      // Ensure the upload directory exists
      Path uploadPath = Path.of(UPLOAD_DIR);
      if (!Files.exists(uploadPath)) {
        Files.createDirectories(uploadPath);
      }

      // Save the file to the upload directory. Handle name conflicts by appending timestamp if necessary.
      String originalFilename = file.getOriginalFilename();
      Path finalFilePath;

      // Check for conflict
      Path potentialPath = uploadPath.resolve(originalFilename);
      if (Files.exists(potentialPath)) {
          // Conflict detected, generate a unique filename
          long currentTimeMillis = System.currentTimeMillis();
          int dotIndex = originalFilename.lastIndexOf('.');
          String baseName = originalFilename.substring(0, Math.max(0, dotIndex));
          String extension = originalFilename.substring(Math.min(dotIndex + 1, originalFilename.length()));
          
          String uniqueFilename = String.valueOf(currentTimeMillis) + "_" + baseName + extension;
          finalFilePath = uploadPath.resolve(uniqueFilename);
      } else {
          // No conflict, use the original filename
          finalFilePath = potentialPath;
      }

      file.transferTo(finalFilePath); // Save the file bytes to the determined path
      return ResponseEntity.ok("File uploaded successfully: " + finalFilePath.toString());
  } catch (IOException e) {
      e.printStackTrace();
      // Return internal server error if saving fails
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to save file due to IO error.");
  }
}
}
