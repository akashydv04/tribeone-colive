package com.tribe.onecolive.controller;

import com.tribe.onecolive.controller.property.PropertyImageRepository;
import com.tribe.onecolive.controller.property.PropertyRepository;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.model.property.PropertyDetailsDTO;
import com.tribe.onecolive.model.property.PropertyImage;
import com.tribe.onecolive.model.tenant.response.TenantDetails;
import com.tribe.onecolive.model.tenant.response.TenantImage;
import com.tribe.onecolive.repository.UserRepository;
import com.tribe.onecolive.repository.tenant.TenantImageRepository;
import com.tribe.onecolive.repository.tenant.TenantRepository;
import com.tribe.onecolive.service.FileStorageService;
import com.tribe.onecolive.util.Utils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/files")
public class FileController {

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PropertyImageRepository propertyImageRepository;

    @Autowired
    private PropertyRepository propertyRepository;

    @Autowired
    private TenantImageRepository tenantImageRepository;

    @Autowired
    private TenantRepository tenantRepository;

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

    /**
     * Serve property image stored as BLOB in MySQL database by image ID
     * Example: GET /api/files/properties/image/{imageId}
     */
    @GetMapping("/properties/image/{imageId}")
    public ResponseEntity<ByteArrayResource> getPropertyImageById(@PathVariable Long imageId) {
        try {
            Optional<PropertyImage> imageOptional = propertyImageRepository.findById(imageId);
            if (imageOptional.isEmpty()
                    || imageOptional.get().getImageData() == null
                    || imageOptional.get().getImageData().length == 0) {
                return ResponseEntity.notFound().build();
            }

            PropertyImage propertyImage = imageOptional.get();
            byte[] imageData = propertyImage.getImageData();

            String contentType = propertyImage.getContentType();
            if (contentType == null || contentType.isBlank()) {
                contentType = Utils.detectImageContentType(imageData);
            }

            MediaType mediaType;
            try {
                mediaType = MediaType.parseMediaType(contentType);
            } catch (Exception e) {
                mediaType = MediaType.APPLICATION_OCTET_STREAM;
                contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
            }

            String ext = Utils.getExtensionForContentType(contentType);
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_TYPE, contentType);
            headers.add(
                    HttpHeaders.CONTENT_DISPOSITION,
                    "inline; filename=property_image_" + imageId + "." + ext);

            return ResponseEntity.ok()
                    .headers(headers)
                    .contentLength(imageData.length)
                    .contentType(mediaType)
                    .body(new ByteArrayResource(imageData));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/upload/property")
    public ResponseEntity<Map<String, String>> uploadPropertyImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "propertyId", required = false) Long propertyId) {
        try {
            User user = Utils.getCurrentAuthenticatedUser(userRepository);

            if (file == null || file.isEmpty()) {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("error", "File cannot be empty");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
            }

            PropertyDetailsDTO property = null;
            if (propertyId != null) {
                Optional<PropertyDetailsDTO> propertyOpt = propertyRepository.findById(propertyId);
                if (propertyOpt.isEmpty()) {
                    Map<String, String> errorResponse = new HashMap<>();
                    errorResponse.put("error", "Property not found");
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
                }
                property = propertyOpt.get();
                if (property.getPropertyOwner() != null
                        && !property.getPropertyOwner().equals(user.getId().toString())) {
                    Map<String, String> errorResponse = new HashMap<>();
                    errorResponse.put("error", "Unauthorized access to property");
                    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse);
                }
            }

            byte[] imageBytes = file.getBytes();
            String contentType = file.getContentType();
            if (contentType == null
                    || contentType.isBlank()
                    || MediaType.APPLICATION_OCTET_STREAM_VALUE.equalsIgnoreCase(contentType)) {
                contentType = Utils.detectImageContentType(imageBytes);
            }

            PropertyImage propertyImage =
                    new PropertyImage(imageBytes, contentType, property, user.getId());
            PropertyImage savedImage = propertyImageRepository.save(propertyImage);

            Map<String, String> response = new HashMap<>();
            response.put("url", "/api/files/properties/image/" + savedImage.getId());
            response.put("imageId", String.valueOf(savedImage.getId()));
            response.put("message", "Property image uploaded successfully");
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to upload property image: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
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

            // Sync the same profile image URL to the tenant table so user and tenant images stay consistent
            String imageUrl = "/api/files/profiles/user/" + user.getId();
            tenantRepository.findByUserId(user.getId()).forEach(tenant -> {
                tenant.setTenantImage(imageUrl);
                tenantRepository.save(tenant);
            });

            Map<String, String> response = new HashMap<>();
            // Return URL to fetch the BLOB image from database
            response.put("url", imageUrl);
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
     * Upload tenant image as BLOB and save to TenantImage entity
     */
    @PostMapping("/upload/tenant")
    public ResponseEntity<Map<String, String>> uploadTenantImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "tenantId", required = false) Long tenantId) {
        try {
            User user = Utils.getCurrentAuthenticatedUser(userRepository);

            if (file == null || file.isEmpty()) {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("error", "File cannot be empty");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
            }

            if (tenantId == null) {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("error", "tenantId is required");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
            }

            com.tribe.onecolive.model.tenant.response.TenantDetails tenantEntity =
                    tenantRepository.findById(tenantId).orElse(null);
            if (tenantEntity == null) {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("error", "Tenant not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
            }

            byte[] imageData = file.getBytes();
            String contentType = file.getContentType();

            TenantImage image =
                    new TenantImage(imageData, contentType, user != null ? user.getId() : null, tenantEntity);
            TenantImage savedImage = tenantImageRepository.save(image);

            Map<String, String> response = new HashMap<>();
            response.put("id", savedImage.getId().toString());
            response.put("url", "/api/files/tenants/image/" + savedImage.getId());
            response.put("contentType", contentType);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to upload tenant image: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Serve tenant image by ID
     */
    @GetMapping("/tenants/image/{id}")
    public ResponseEntity<ByteArrayResource> getTenantImage(@PathVariable Long id) {
        try {
            TenantImage image = tenantImageRepository.findById(id).orElse(null);
            if (image == null || image.getImageData() == null) {
                return ResponseEntity.notFound().build();
            }

            MediaType mediaType = MediaType.parseMediaType(image.getContentType());
            if (mediaType == null) {
                mediaType = MediaType.APPLICATION_OCTET_STREAM;
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(mediaType);
            headers.setContentLength(image.getImageData().length);

            return ResponseEntity.ok()
                    .headers(headers)
                    .contentLength(image.getImageData().length)
                    .contentType(mediaType)
                    .body(new ByteArrayResource(image.getImageData()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Get all images for a tenant
     */
    @GetMapping("/tenants/{tenantId}")
    public ResponseEntity<Map<String, Object>> getTenantImages(@PathVariable Long tenantId) {
        try {
            List<TenantImage> images = tenantImageRepository.findByTenantId(tenantId);

            List<Map<String, Object>> imageList = new ArrayList<>();
            for (TenantImage image : images) {
                Map<String, Object> imageInfo = new HashMap<>();
                imageInfo.put("id", image.getId());
                imageInfo.put("url", "/api/files/tenants/image/" + image.getId());
                imageInfo.put("contentType", image.getContentType());
                imageList.add(imageInfo);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("tenantId", tenantId);
            response.put("images", imageList);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to get tenant images: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    private String detectContentType(byte[] imageData) {
        return Utils.detectImageContentType(imageData);
    }
}