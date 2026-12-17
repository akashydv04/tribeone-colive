package com.keshavnest.keshavnest.controller;

import com.keshavnest.keshavnest.service.FileStorageService;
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

@RestController
@RequestMapping("/api/files")
public class FileController {

    @Autowired
    private FileStorageService fileStorageService;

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
        System.out.println("--- FILE UPLOAD REQUEST RECEIVED ---");
        System.out.println("Original Filename: " + file.getOriginalFilename());
        System.out.println("File Size: " + file.getSize());
        
        try {
            String fileUrl = fileStorageService.storeProfileImage(file);
            System.out.println("File stored successfully. URL: " + fileUrl);
            
            Map<String, String> response = new HashMap<>();
            response.put("url", fileUrl);
            response.put("message", "Profile image uploaded successfully");
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            System.err.println("Error storing file: " + e.getMessage());
            e.printStackTrace();
            
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to upload profile image: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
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
}