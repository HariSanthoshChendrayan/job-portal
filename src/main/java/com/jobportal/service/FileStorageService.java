package com.jobportal.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
public class FileStorageService {

    private final Path fileStorageLocation;
    private final List<String> allowedExtensions;

    public FileStorageService(
        @Value("${file.upload-dir:uploads/resumes/}") String uploadDir,
        @Value("${file.allowed-extensions:pdf,doc,docx,rtf}") String allowedExts
    ) {
        this.fileStorageLocation = Paths.get(uploadDir).toAbsolutePath().normalize();
        this.allowedExtensions = Arrays.asList(allowedExts.toLowerCase().split(","));

        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception ex) {
            throw new RuntimeException("Could not create resume upload directory at: " + uploadDir, ex);
        }
    }

    public static class StoredFileMeta {
        private final String fileName;
        private final String filePath;
        private final long fileSize;

        public StoredFileMeta(String fileName, String filePath, long fileSize) {
            this.fileName = fileName;
            this.filePath = filePath;
            this.fileSize = fileSize;
        }

        public String getFileName() {
            return fileName;
        }

        public String getFilePath() {
            return filePath;
        }

        public long getFileSize() {
            return fileSize;
        }
    }

    public StoredFileMeta storeFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Cannot store an empty file.");
        }

        String originalFileName = StringUtils.cleanPath(
            file.getOriginalFilename() != null ? file.getOriginalFilename() : "resume.pdf"
        );

        if (originalFileName.contains("..")) {
            throw new IllegalArgumentException("Filename contains invalid path sequence: " + originalFileName);
        }

        // Validate extension
        String extension = getFileExtension(originalFileName).toLowerCase();
        if (!allowedExtensions.contains(extension)) {
            throw new IllegalArgumentException("Invalid file type: ." + extension + ". Allowed formats: " + allowedExtensions);
        }

        // Generate unique filename to avoid overwrites
        String uniqueFileName = UUID.randomUUID().toString() + "_" + originalFileName.replaceAll("[^a-zA-Z0-9.-]", "_");

        try {
            Path targetLocation = this.fileStorageLocation.resolve(uniqueFileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            return new StoredFileMeta(originalFileName, targetLocation.toString(), file.getSize());
        } catch (IOException ex) {
            throw new RuntimeException("Could not store file " + originalFileName + ". Please try again!", ex);
        }
    }

    public Resource loadFileAsResource(String filePath) {
        try {
            Path path = Paths.get(filePath).normalize();
            Resource resource = new UrlResource(path.toUri());
            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new RuntimeException("Resume file not found or not readable: " + filePath);
            }
        } catch (MalformedURLException ex) {
            throw new RuntimeException("File path is invalid: " + filePath, ex);
        }
    }

    public void deleteFile(String filePath) {
        if (filePath != null && !filePath.isBlank()) {
            try {
                Path path = Paths.get(filePath).normalize();
                Files.deleteIfExists(path);
            } catch (IOException e) {
                // Log and continue
            }
        }
    }

    private String getFileExtension(String fileName) {
        int lastIndex = fileName.lastIndexOf('.');
        if (lastIndex == -1 || lastIndex == fileName.length() - 1) {
            return "";
        }
        return fileName.substring(lastIndex + 1);
    }
}
