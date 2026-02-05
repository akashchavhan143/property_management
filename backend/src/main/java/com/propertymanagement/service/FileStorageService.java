package com.propertymanagement.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.File;

public interface FileStorageService {

    /**
     * Upload file to storage (Local or S3 based on environment)
     * @param file the file to upload
     * @param folder the folder path for organization
     * @return URL of uploaded file
     */
    String uploadFile(MultipartFile file, String folder);

    /**
     * Delete file from storage
     * @param fileKey the key/path of file
     */
    void deleteFile(String fileKey);

    /**
     * Get file URL
     * @param fileKey the key/path of file
     * @return URL of file
     */
    String getFileUrl(String fileKey);
}
