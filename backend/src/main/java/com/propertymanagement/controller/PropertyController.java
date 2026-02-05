package com.propertymanagement.controller;

import com.propertymanagement.dto.request.PropertyRequest;
import com.propertymanagement.dto.response.PropertyResponse;
import com.propertymanagement.entity.PropertyType;
import com.propertymanagement.service.PropertyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/properties")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class PropertyController {

    private final PropertyService propertyService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<PropertyResponse> createProperty(
            @Valid @ModelAttribute PropertyRequest request,
            @RequestParam(required = false) MultipartFile thumbnail,
            Authentication authentication
    ) {
        log.info("Create property request received");
        Long agentId = getAgentId(authentication);
        PropertyResponse response = propertyService.createProperty(request, agentId, thumbnail);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<PropertyResponse> updateProperty(
            @PathVariable Long id,
            @Valid @ModelAttribute PropertyRequest request,
            @RequestParam(required = false) MultipartFile thumbnail,
            Authentication authentication
    ) {
        log.info("Update property request received for id: {}", id);
        Long agentId = getAgentId(authentication);
        PropertyResponse response = propertyService.updateProperty(id, request, agentId, thumbnail);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PropertyResponse> getProperty(@PathVariable Long id) {
        log.info("Get property request for id: {}", id);
        PropertyResponse response = propertyService.getPropertyById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<Page<PropertyResponse>> getAllProperties(Pageable pageable) {
        log.info("Get all properties request");
        Page<PropertyResponse> response = propertyService.getAllProperties(pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    public ResponseEntity<Page<PropertyResponse>> searchProperties(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String propertyType,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) Integer bhk,
            Pageable pageable
    ) {
        log.info("Search properties request - city: {}, type: {}, bhk: {}", city, propertyType, bhk);

        PropertyType type = null;
        if (propertyType != null && !propertyType.isEmpty()) {
            type = PropertyType.valueOf(propertyType.toUpperCase());
        }

        Page<PropertyResponse> response = propertyService.searchProperties(city, type, minPrice, maxPrice, bhk, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/agent/{agentId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<List<PropertyResponse>> getAgentProperties(@PathVariable Long agentId) {
        log.info("Get agent properties request for agent id: {}", agentId);
        List<PropertyResponse> response = propertyService.getAgentProperties(agentId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<Map<String, String>> deleteProperty(
            @PathVariable Long id,
            Authentication authentication
    ) {
        log.info("Delete property request for id: {}", id);
        Long agentId = getAgentId(authentication);
        propertyService.deleteProperty(id, agentId);
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Property deleted successfully");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/images")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<Map<String, String>> uploadImages(
            @PathVariable Long id,
            @RequestParam("images") List<MultipartFile> images
    ) {
        log.info("Upload images request for property id: {}", id);
        propertyService.uploadPropertyImages(id, images);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Images uploaded successfully");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{id}/video")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<Map<String, String>> uploadVideo(
            @PathVariable Long id,
            @RequestParam("video") MultipartFile video
    ) {
        log.info("Upload video request for property id: {}", id);
        propertyService.uploadPropertyVideo(id, video);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Video uploaded successfully");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    private Long getAgentId(Authentication authentication) {
        // This should be extracted from JWT token in real implementation
        // For now, using a simple approach - in production, decode JWT and get user ID
        return 1L; // Placeholder - implement proper user extraction
    }
}
