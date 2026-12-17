package com.keshavnest.keshavnest.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    @Value("${app.server.base-url:http://localhost:8005}")
    private String baseUrl;

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
        "jpg", "jpeg", "png", "gif", "pdf", "doc", "docx");

    private static final String INVOICE_FOLDER = "invoices";
    private static final String PROFILE_FOLDER = "profiles";
    private static final String DOCUMENTS_FOLDER = "documents";

    public String storeInvoiceFile(byte[] fileData, String originalFileName) throws IOException {
        return storeFile(fileData, originalFileName, INVOICE_FOLDER);
    }

    public String storeProfileImage(MultipartFile file) throws IOException {
        return storeFile(file, PROFILE_FOLDER);
    }

    public String storeDocument(MultipartFile file) throws IOException {
        return storeFile(file, DOCUMENTS_FOLDER);
    }

    private String storeFile(byte[] fileData, String originalFileName, String folder) throws IOException {
        // Create directory if it doesn't exist
        Path folderPath = Paths.get(uploadDir, folder);
        Files.createDirectories(folderPath);

        // Generate unique filename
        String fileExtension = getFileExtension(originalFileName);
        validateExtension(fileExtension);
        String uniqueFileName = UUID.randomUUID().toString() + "." + fileExtension;
        
        // Store file
        Path filePath = folderPath.resolve(uniqueFileName);
        Files.write(filePath, fileData);

        // Return unique URL
        return generateFileUrl(folder, uniqueFileName);
    }

    private String storeFile(MultipartFile file, String folder) throws IOException {
        if (file.isEmpty()) {
            throw new IOException("Cannot store empty file");
        }

        // Create directory if it doesn't exist
        Path folderPath = Paths.get(uploadDir, folder);
        Files.createDirectories(folderPath);

        // Generate unique filename
        String originalFileName = file.getOriginalFilename();
        String fileExtension = getFileExtension(originalFileName);
        validateExtension(fileExtension);
        String uniqueFileName = UUID.randomUUID().toString() + "." + fileExtension;
        
        // Store file
        Path filePath = folderPath.resolve(uniqueFileName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        // Return unique URL
        return generateFileUrl(folder, uniqueFileName);
    }

    public byte[] loadFile(String folder, String fileName) throws IOException {
        Path root = Paths.get(uploadDir).toAbsolutePath().normalize();
        Path filePath = root.resolve(folder).resolve(fileName).normalize();
        if (!filePath.startsWith(root) || !Files.exists(filePath)) {
            throw new IOException("File not found");
        }
        return Files.readAllBytes(filePath);
    }

    public byte[] loadInvoiceFile(String fileName) throws IOException {
        return loadFile(INVOICE_FOLDER, fileName);
    }

    public byte[] loadProfileImage(String fileName) throws IOException {
        return loadFile(PROFILE_FOLDER, fileName);
    }

    public byte[] loadDocument(String fileName) throws IOException {
        return loadFile(DOCUMENTS_FOLDER, fileName);
    }

    public boolean deleteFile(String folder, String fileName) {
        try {
            Path filePath = Paths.get(uploadDir, folder, fileName);
            return Files.deleteIfExists(filePath);
        } catch (IOException e) {
            return false;
        }
    }

    public boolean deleteInvoiceFile(String fileName) {
        return deleteFile(INVOICE_FOLDER, fileName);
    }

    public String generateFileUrl(String folder, String fileName) {
        return baseUrl + "/api/files/" + folder + "/" + fileName;
    }

    public String extractFileNameFromUrl(String fileUrl) {
        if (fileUrl == null || fileUrl.isEmpty()) {
            return null;
        }
        return fileUrl.substring(fileUrl.lastIndexOf('/') + 1);
    }

    public String extractFolderFromUrl(String fileUrl) {
        if (fileUrl == null || fileUrl.isEmpty()) {
            return null;
        }
        String[] parts = fileUrl.split("/");
        if (parts.length >= 2) {
            return parts[parts.length - 2]; // Second to last part is the folder
        }
        return null;
    }

    private String getFileExtension(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return "";
        }
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex == -1) {
            return "";
        }
        return fileName.substring(lastDotIndex + 1).toLowerCase();
    }

    private void validateExtension(String extension) throws IOException {
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IOException("Unsupported file type");
        }
    }

    public void ensureDirectoryExists(String directoryPath) {
        try {
            Path path = Paths.get(directoryPath);
            Files.createDirectories(path);
        } catch (IOException e) {
            throw new RuntimeException("Could not create directory: " + directoryPath, e);
        }
    }

    public long getFileSize(String folder, String fileName) throws IOException {
        Path filePath = Paths.get(uploadDir, folder, fileName);
        if (!Files.exists(filePath)) {
            throw new IOException("File not found: " + fileName);
        }
        return Files.size(filePath);
    }

    public boolean fileExists(String folder, String fileName) {
        Path filePath = Paths.get(uploadDir, folder, fileName);
        return Files.exists(filePath);
    }
}