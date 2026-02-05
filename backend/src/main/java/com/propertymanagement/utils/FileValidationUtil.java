package com.propertymanagement.utils;

import com.propertymanagement.exception.BadRequestException;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class FileValidationUtil {

    private static final Set<String> ALLOWED_IMAGE_EXTENSIONS = new HashSet<>(Arrays.asList(
            "jpg", "jpeg", "png", "gif", "webp"
    ));

    private static final Set<String> ALLOWED_VIDEO_EXTENSIONS = new HashSet<>(Arrays.asList(
            "mp4", "avi", "mov", "mkv", "flv", "webm"
    ));

    private static final Set<String> ALLOWED_IMAGE_MIME_TYPES = new HashSet<>(Arrays.asList(
            "image/jpeg", "image/png", "image/gif", "image/webp"
    ));

    private static final Set<String> ALLOWED_VIDEO_MIME_TYPES = new HashSet<>(Arrays.asList(
            "video/mp4", "video/x-msvideo", "video/quicktime", "video/x-matroska",
            "video/x-flv", "video/webm"
    ));

    private static final long MAX_IMAGE_SIZE = 10 * 1024 * 1024; // 10MB

    private static final long MAX_VIDEO_SIZE = 500 * 1024 * 1024; // 500MB

    public static void validateImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("File cannot be empty");
        }

        if (file.getSize() > MAX_IMAGE_SIZE) {
            throw new BadRequestException("Image size cannot exceed 10MB");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_IMAGE_MIME_TYPES.contains(contentType.toLowerCase())) {
            throw new BadRequestException("Invalid image format. Allowed: JPEG, PNG, GIF, WebP");
        }

        String filename = file.getOriginalFilename();
        if (filename == null) {
            throw new BadRequestException("File name is required");
        }

        String extension = getFileExtension(filename).toLowerCase();
        if (!ALLOWED_IMAGE_EXTENSIONS.contains(extension)) {
            throw new BadRequestException("Invalid image extension");
        }
    }

    public static void validateVideo(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("File cannot be empty");
        }

        if (file.getSize() > MAX_VIDEO_SIZE) {
            throw new BadRequestException("Video size cannot exceed 500MB");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_VIDEO_MIME_TYPES.contains(contentType.toLowerCase())) {
            throw new BadRequestException("Invalid video format. Allowed: MP4, AVI, MOV, MKV, FLV, WebM");
        }

        String filename = file.getOriginalFilename();
        if (filename == null) {
            throw new BadRequestException("File name is required");
        }

        String extension = getFileExtension(filename).toLowerCase();
        if (!ALLOWED_VIDEO_EXTENSIONS.contains(extension)) {
            throw new BadRequestException("Invalid video extension");
        }
    }

    public static String getFileExtension(String filename) {
        int lastIndex = filename.lastIndexOf('.');
        return (lastIndex > 0) ? filename.substring(lastIndex + 1) : "";
    }

    public static String generateUniqueFileName(String originalFilename) {
        String timestamp = System.currentTimeMillis() + "";
        String extension = getFileExtension(originalFilename);
        return timestamp + "." + extension;
    }
}
