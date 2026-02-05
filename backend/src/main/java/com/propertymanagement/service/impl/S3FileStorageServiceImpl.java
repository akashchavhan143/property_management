package com.propertymanagement.service.impl;

import com.propertymanagement.config.S3Config;
import com.propertymanagement.exception.BadRequestException;
import com.propertymanagement.service.FileStorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;

@Slf4j
@Service
public class S3FileStorageServiceImpl implements FileStorageService {

    @Autowired(required = false)
    private S3Config s3Config;

    @Value("${app.env}")
    private String environment;

    private S3Client s3Client;

    private void initializeS3Client() {
        if (s3Client == null && s3Config != null) {
            AwsBasicCredentials awsCreds = AwsBasicCredentials.create(
                    s3Config.getAccessKey(),
                    s3Config.getSecretKey()
            );

            s3Client = S3Client.builder()
                    .region(Region.of(s3Config.getRegion()))
                    .credentialsProvider(StaticCredentialsProvider.create(awsCreds))
                    .build();
        }
    }

    @Override
    public String uploadFile(MultipartFile file, String folder) {
        if (!"prod".equals(environment)) {
            log.warn("S3FileStorageService should be used in prod environment");
        }

        if (file == null || file.isEmpty()) {
            throw new BadRequestException("File cannot be empty");
        }

        try {
            initializeS3Client();

            if (s3Client == null) {
                throw new BadRequestException("S3 client not configured properly");
            }

            // Generate unique key
            String fileKey = folder + "/" + System.currentTimeMillis() + "_" + file.getOriginalFilename();

            // Upload to S3
            PutObjectRequest putObjRequest = PutObjectRequest.builder()
                    .bucket(s3Config.getBucketName())
                    .key(fileKey)
                    .contentType(file.getContentType())
                    .build();

            s3Client.putObject(putObjRequest, RequestBody.fromBytes(file.getBytes()));

            String fileUrl = "https://" + s3Config.getBucketName() + ".s3." + s3Config.getRegion() + ".amazonaws.com/" + fileKey;
            log.info("File uploaded to S3: {}", fileUrl);

            return fileUrl;

        } catch (IOException e) {
            log.error("Error uploading file to S3: {}", e.getMessage());
            throw new BadRequestException("Error uploading file to S3: " + e.getMessage());
        }
    }

    @Override
    public void deleteFile(String fileKey) {
        try {
            initializeS3Client();

            if (s3Client == null) {
                throw new BadRequestException("S3 client not configured properly");
            }

            DeleteObjectRequest deleteObjRequest = DeleteObjectRequest.builder()
                    .bucket(s3Config.getBucketName())
                    .key(fileKey)
                    .build();

            s3Client.deleteObject(deleteObjRequest);
            log.info("File deleted from S3: {}", fileKey);

        } catch (Exception e) {
            log.error("Error deleting file from S3: {}", e.getMessage());
            throw new BadRequestException("Error deleting file from S3: " + e.getMessage());
        }
    }

    @Override
    public String getFileUrl(String fileKey) {
        return "https://" + s3Config.getBucketName() + ".s3." + s3Config.getRegion() + ".amazonaws.com/" + fileKey;
    }
}
