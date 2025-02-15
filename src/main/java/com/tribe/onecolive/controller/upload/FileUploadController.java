package com.tribe.onecolive.controller.upload;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

@RestController
@RequestMapping("/upload")
public class FileUploadController {

    private static final String UPLOAD_DIR = "uploads/";

    @PostMapping
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Please select a file to upload.");
        }

        try {
            // Ensure the upload directory exists
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // Save the file to the upload directory
            String filename = file.getOriginalFilename();
            Path filePath = uploadPath.resolve(filename);

            if (Files.exists(filePath)) {
                // File already exists, append current time millisecond to the filename
                long currentTimeMillis = System.currentTimeMillis();
                int dotIndex = filename.lastIndexOf('.');
                String filenameWithoutExtension = filename.substring(0, dotIndex);
                String fileExtension = filename.substring(dotIndex);
                filename = filenameWithoutExtension + "_" + currentTimeMillis + fileExtension;
                filePath = uploadPath.resolve(filename);
            }

            Files.copy(file.getInputStream(), filePath);

            return ResponseEntity.ok("File uploaded successfully: " + filePath.toString());
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to upload file.");
        }
    }

    @GetMapping("/{filename}")
    public ResponseEntity<byte[]> getFile(@PathVariable String filename) throws IOException {
        Path filePath = Paths.get(UPLOAD_DIR + filename);
        
        if (!Files.exists(filePath)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }

        byte[] fileBytes = Files.readAllBytes(filePath);
        String contentType = Files.probeContentType(filePath); // Detect content type dynamically

        return ResponseEntity.ok()
                .contentType(contentType != null ? MediaType.parseMediaType(contentType) : MediaType.APPLICATION_OCTET_STREAM)
                .body(fileBytes);
    }

    @GetMapping("/all")
    public ResponseEntity<List<String>> getAllImages() throws IOException {
        List<String> imageFiles = new ArrayList<>();

        try (Stream<Path> paths = Files.list(Paths.get(UPLOAD_DIR))) {
            paths.filter(Files::isRegularFile).forEach(path -> imageFiles.add(path.getFileName().toString()));
        }

        return ResponseEntity.ok(imageFiles);
    }



}

