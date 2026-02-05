package com.propertymanagement.service.impl;

import com.propertymanagement.exception.BadRequestException;
import com.propertymanagement.service.FileStorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Slf4j
@Service
public class LocalFileStorageServiceImpl implements FileStorageService {

    @Value("${file.upload.dir}")
    private String uploadDir;

    @Value("${app.env}")
    private String environment;

    @Override
    public String uploadFile(MultipartFile file, String folder) {
        if (!"dev".equals(environment)) {
            log.warn("LocalFileStorageService should only be used in dev environment");
        }

        if (file == null || file.isEmpty()) {
            throw new BadRequestException("File cannot be empty");
        }

        try {
            // Create folder structure
            String folderPath = uploadDir + File.separator + folder;
            Path path = Paths.get(folderPath);
            Files.createDirectories(path);

            // Generate unique filename
            String filename = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path filePath = path.resolve(filename);

            // Save file
            Files.write(filePath, file.getBytes());

            // Return relative path URL
            String fileUrl = "/api/v1/files/" + folder + "/" + filename;
            log.info("File uploaded successfully: {}", fileUrl);

            return fileUrl;

        } catch (IOException e) {
            log.error("Error uploading file: {}", e.getMessage());
            throw new BadRequestException("Error uploading file: " + e.getMessage());
        }
    }

    @Override
    public void deleteFile(String fileKey) {
        try {
            Path filePath = Paths.get(uploadDir, fileKey);
            Files.deleteIfExists(filePath);
            log.info("File deleted successfully: {}", fileKey);
        } catch (IOException e) {
            log.error("Error deleting file: {}", e.getMessage());
            throw new BadRequestException("Error deleting file: " + e.getMessage());
        }
    }

    @Override
    public String getFileUrl(String fileKey) {
        return "/api/v1/files/" + fileKey;
    }
}
