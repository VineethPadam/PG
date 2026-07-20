package com.example.pgmanagement.pg.serviceImpl;

import com.example.pgmanagement.pg.service.CloudinaryService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * Local file-based image storage.
 * Saves uploaded files to the ./uploads/ directory and returns a URL path.
 */
@Service
public class CloudinaryServiceImpl implements CloudinaryService {

    private static final String UPLOAD_DIR = "uploads";

    public CloudinaryServiceImpl() {
        // Ensure the uploads directory exists on startup
        try {
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
        } catch (IOException e) {
            throw new RuntimeException("Could not create upload directory", e);
        }
    }

    @Override
    public String uploadImage(MultipartFile file, String folder) {
        try {
            // Create subfolder if needed
            Path folderPath = Paths.get(UPLOAD_DIR, folder);
            if (!Files.exists(folderPath)) {
                Files.createDirectories(folderPath);
            }

            // Generate unique filename
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String newFilename = UUID.randomUUID().toString() + extension;

            // Save file
            Path targetPath = folderPath.resolve(newFilename);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            // Return URL path that maps to our resource handler
            return "/uploads/" + folder + "/" + newFilename;
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload image locally", e);
        }
    }

    @Override
    public void deleteImage(String publicId) {
        // publicId is the URL path like /uploads/pg-images/uuid.png
        try {
            if (publicId != null && publicId.startsWith("/uploads/")) {
                Path filePath = Paths.get(publicId.substring(1)); // remove leading /
                Files.deleteIfExists(filePath);
            }
        } catch (IOException e) {
            System.err.println("[LocalStorage] Failed to delete image: " + e.getMessage());
        }
    }
}
