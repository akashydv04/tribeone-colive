package com.tribe.onecolive.controller;

import com.tribe.onecolive.model.User;
import com.tribe.onecolive.repository.UserRepository;
import com.tribe.onecolive.service.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/files")
public class FileController {

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/invoices/{fileName}")
    public ResponseEntity<ByteArrayResource> downloadInvoice(@PathVariable String fileName) {
        try {
            byte[] fileData = fileStorageService.loadInvoiceFile(fileName);
            ByteArrayResource resource = new ByteArrayResource(fileData);

            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=" + fileName);
            headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_PDF_VALUE);

            return ResponseEntity.ok()
                    .headers(headers)
                    .contentLength(fileData.length)
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(resource);

        } catch (IOException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/invoices/{fileName}/download")
    public ResponseEntity<ByteArrayResource> downloadInvoiceAsAttachment(@PathVariable String fileName) {
        try {
            byte[] fileData = fileStorageService.loadInvoiceFile(fileName);
            ByteArrayResource resource = new ByteArrayResource(fileData);

            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName);
            headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_PDF_VALUE);

            return ResponseEntity.ok()
                    .headers(headers)
                    .contentLength(fileData.length)
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(resource);

        } catch (IOException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/profiles/{fileName}")
    public ResponseEntity<ByteArrayResource> getProfileImage(@PathVariable String fileName) {
        try {
            byte[] fileData = fileStorageService.loadProfileImage(fileName);
            ByteArrayResource resource = new ByteArrayResource(fileData);

            String contentType = getContentTypeFromFileName(fileName);
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_TYPE, contentType);

            return ResponseEntity.ok()
                    .headers(headers)
                    .contentLength(fileData.length)
                    .contentType(MediaType.parseMediaType(contentType))
                    .body(resource);

        } catch (IOException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Serve profile image stored as BLOB in MySQL database by user ID
     * Example: GET /api/files/profiles/user/{userId}
     */
    @GetMapping("/profiles/user/{userId}")
    public ResponseEntity<ByteArrayResource> getProfileImageByUserId(@PathVariable Long userId) {
        try {
            Optional<User> userOptional = userRepository.findById(userId);
            if (userOptional.isEmpty() || userOptional.get().getProfileImage() == null) {
                return ResponseEntity.notFound().build();
            }

            User user = userOptional.get();
            byte[] imageData = user.getProfileImage();

            // Detect content type from image magic bytes (default to jpeg)
            String contentType = detectContentType(imageData);

            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_TYPE, contentType);
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=profile_" + userId + ".jpg");

            return ResponseEntity.ok()
                    .headers(headers)
                    .contentLength(imageData.length)
                    .contentType(MediaType.parseMediaType(contentType))
                    .body(new ByteArrayResource(imageData));

        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/documents/{fileName}")
    public ResponseEntity<ByteArrayResource> getDocument(@PathVariable String fileName) {
        try {
            byte[] fileData = fileStorageService.loadDocument(fileName);
            ByteArrayResource resource = new ByteArrayResource(fileData);

            String contentType = getContentTypeFromFileName(fileName);
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=" + fileName);
            headers.add(HttpHeaders.CONTENT_TYPE, contentType);

            return ResponseEntity.ok()
                    .headers(headers)
                    .contentLength(fileData.length)
                    .contentType(MediaType.parseMediaType(contentType))
                    .body(resource);

        } catch (IOException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/upload/profile")
    public ResponseEntity<Map<String, String>> uploadProfileImage(@RequestParam("file") MultipartFile file) {
        try {
            // Get current authenticated user
            com.tribe.onecolive.model.User user = com.tribe.onecolive.util.Utils.getCurrentAuthenticatedUser(userRepository);

            // Convert MultipartFile to byte[] and store as BLOB in MySQL
            byte[] imageBytes = file.getBytes();
            user.setProfileImage(imageBytes);
            userRepository.save(user);

            Map<String, String> response = new HashMap<>();
            // Return URL to fetch the BLOB image from database
            response.put("url", "/api/files/profiles/user/" + user.getId());
            response.put("message", "Profile image uploaded successfully");
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to upload profile image: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @PostMapping("/upload/document")
    public ResponseEntity<Map<String, String>> uploadDocument(@RequestParam("file") MultipartFile file) {
        try {
            String fileUrl = fileStorageService.storeDocument(file);
            Map<String, String> response = new HashMap<>();
            response.put("url", fileUrl);
            response.put("message", "Document uploaded successfully");
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to upload document: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @DeleteMapping("/invoices/{fileName}")
    public ResponseEntity<Map<String, String>> deleteInvoice(@PathVariable String fileName) {
        boolean deleted = fileStorageService.deleteInvoiceFile(fileName);
        Map<String, String> response = new HashMap<>();
        
        if (deleted) {
            response.put("message", "Invoice file deleted successfully");
            return ResponseEntity.ok(response);
        } else {
            response.put("error", "Failed to delete invoice file");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }

    @GetMapping("/info/{folder}/{fileName}")
    public ResponseEntity<Map<String, Object>> getFileInfo(@PathVariable String folder, @PathVariable String fileName) {
        try {
            if (!fileStorageService.fileExists(folder, fileName)) {
                return ResponseEntity.notFound().build();
            }

            long fileSize = fileStorageService.getFileSize(folder, fileName);
            String fileUrl = fileStorageService.generateFileUrl(folder, fileName);

            Map<String, Object> fileInfo = new HashMap<>();
            fileInfo.put("fileName", fileName);
            fileInfo.put("folder", folder);
            fileInfo.put("size", fileSize);
            fileInfo.put("url", fileUrl);
            fileInfo.put("exists", true);

            return ResponseEntity.ok(fileInfo);
        } catch (IOException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to get file info: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    private String getContentTypeFromFileName(String fileName) {
        String extension = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();
        switch (extension) {
            case "pdf":
                return MediaType.APPLICATION_PDF_VALUE;
            case "jpg":
            case "jpeg":
                return MediaType.IMAGE_JPEG_VALUE;
            case "png":
                return MediaType.IMAGE_PNG_VALUE;
            case "gif":
                return MediaType.IMAGE_GIF_VALUE;
            case "txt":
                return MediaType.TEXT_PLAIN_VALUE;
            case "json":
                return MediaType.APPLICATION_JSON_VALUE;
            case "xml":
                return MediaType.APPLICATION_XML_VALUE;
            default:
                return MediaType.APPLICATION_OCTET_STREAM_VALUE;
        }
    }

    /**
     * Detect image content type from magic bytes (file signature).
     * Defaults to JPEG if unknown.
     */
    private String detectContentType(byte[] imageData) {
        if (imageData == null || imageData.length < 4) {
            return MediaType.IMAGE_JPEG_VALUE;
        }

        // PNG signature: 89 50 4E 47
        if (imageData[0] == (byte) 0x89 && imageData[1] == 0x50
                && imageData[2] == 0x4E && imageData[3] == 0x47) {
            return MediaType.IMAGE_PNG_VALUE;
        }

        // JPEG signature: FF D8 FF
        if (imageData[0] == (byte) 0xFF && imageData[1] == (byte) 0xD8 && imageData[2] == (byte) 0xFF) {
            return MediaType.IMAGE_JPEG_VALUE;
        }

        // GIF signature: 47 49 46
        if (imageData[0] == 0x47 && imageData[1] == 0x49 && imageData[2] == 0x46) {
            return MediaType.IMAGE_GIF_VALUE;
        }

        // WebP signature: 52 49 46 42 .... 57 45 42 50
        if (imageData.length >= 12 && imageData[0] == 0x52 && imageData[1] == 0x49
                && imageData[2] == 0x46 && imageData[3] == 0x42
                && imageData[8] == 0x57 && imageData[9] == 0x45
                && imageData[10] == 0x42 && imageData[11] == 0x50) {
            return "image/webp";
        }

        return MediaType.IMAGE_JPEG_VALUE;
    }

    /**
     * Generic media upload endpoint (e.g., for chat messages, posts, etc.)
     * Stores uploaded file as BLOB in MySQL database for the current authenticated user
     * Example: POST /api/media-upload with multipart file
     */
    @PostMapping("/media-upload")
    public ResponseEntity<Map<String, String>> uploadMedia(@RequestParam("file") MultipartFile file) {
        try {
            // Get current authenticated user
            com.tribe.onecolive.model.User user = com.tribe.onecolive.util.Utils.getCurrentAuthenticatedUser(userRepository);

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