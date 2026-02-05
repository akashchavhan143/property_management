package com.propertymanagement.service.impl;

import com.propertymanagement.dto.request.PropertyRequest;
import com.propertymanagement.dto.response.PropertyResponse;
import com.propertymanagement.dto.response.UserResponse;
import com.propertymanagement.entity.Property;
import com.propertymanagement.entity.PropertyImage;
import com.propertymanagement.entity.PropertyType;
import com.propertymanagement.entity.MediaType;
import com.propertymanagement.exception.BadRequestException;
import com.propertymanagement.exception.ResourceNotFoundException;
import com.propertymanagement.repository.PropertyRepository;
import com.propertymanagement.repository.PropertyImageRepository;
import com.propertymanagement.repository.UserRepository;
import com.propertymanagement.service.PropertyService;
import com.propertymanagement.service.FileStorageService;
import com.propertymanagement.utils.FileValidationUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class PropertyServiceImpl implements PropertyService {

    private final PropertyRepository propertyRepository;

    private final PropertyImageRepository propertyImageRepository;

    private final UserRepository userRepository;

    @Autowired
    @Qualifier("localFileStorageServiceImpl")
    private FileStorageService fileStorageService;

    @Override
    public PropertyResponse createProperty(PropertyRequest request, Long agentId, MultipartFile thumbnail) {
        log.info("Creating property for agent: {}", agentId);

        var agent = userRepository.findById(agentId)
                .orElseThrow(() -> new ResourceNotFoundException("Agent not found"));

        String thumbnailUrl = null;
        if (thumbnail != null && !thumbnail.isEmpty()) {
            FileValidationUtil.validateImage(thumbnail);
            thumbnailUrl = fileStorageService.uploadFile(thumbnail, "properties/thumbnails");
        }

        Property property = Property.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .address(request.getAddress())
                .city(request.getCity())
                .state(request.getState())
                .zipCode(request.getZipCode())
                .country(request.getCountry())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .price(request.getPrice())
                .propertyType(PropertyType.valueOf(request.getPropertyType().toUpperCase()))
                .bhk(request.getBhk())
                .areaInSqFt(request.getAreaInSqFt())
                .bathrooms(request.getBathrooms())
                .parking(request.getParking())
                .furnished(request.getFurnished())
                .amenities(request.getAmenities())
                .agent(agent)
                .available(request.getAvailable())
                .thumbnailUrl(thumbnailUrl)
                .build();

        Property savedProperty = propertyRepository.save(property);
        log.info("Property created successfully with id: {}", savedProperty.getId());

        return mapToPropertyResponse(savedProperty);
    }

    @Override
    public PropertyResponse updateProperty(Long id, PropertyRequest request, Long agentId, MultipartFile thumbnail) {
        log.info("Updating property: {} for agent: {}", id, agentId);

        Property property = propertyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found"));

        // Verify agent ownership
        if (!property.getAgent().getId().equals(agentId)) {
            throw new BadRequestException("You can only update your own properties");
        }

        // Update basic fields
        property.setTitle(request.getTitle());
        property.setDescription(request.getDescription());
        property.setAddress(request.getAddress());
        property.setCity(request.getCity());
        property.setState(request.getState());
        property.setZipCode(request.getZipCode());
        property.setCountry(request.getCountry());
        property.setLatitude(request.getLatitude());
        property.setLongitude(request.getLongitude());
        property.setPrice(request.getPrice());
        property.setPropertyType(PropertyType.valueOf(request.getPropertyType().toUpperCase()));
        property.setBhk(request.getBhk());
        property.setAreaInSqFt(request.getAreaInSqFt());
        property.setBathrooms(request.getBathrooms());
        property.setParking(request.getParking());
        property.setFurnished(request.getFurnished());
        property.setAmenities(request.getAmenities());
        property.setAvailable(request.getAvailable());

        // Update thumbnail if provided
        if (thumbnail != null && !thumbnail.isEmpty()) {
            FileValidationUtil.validateImage(thumbnail);
            
            // Delete old thumbnail
            if (property.getThumbnailUrl() != null) {
                fileStorageService.deleteFile(property.getThumbnailUrl());
            }
            
            String newThumbnailUrl = fileStorageService.uploadFile(thumbnail, "properties/thumbnails");
            property.setThumbnailUrl(newThumbnailUrl);
        }

        Property updatedProperty = propertyRepository.save(property);
        log.info("Property updated successfully: {}", id);

        return mapToPropertyResponse(updatedProperty);
    }

    @Override
    public PropertyResponse getPropertyById(Long id) {
        Property property = propertyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found"));
        return mapToPropertyResponse(property);
    }

    @Override
    public Page<PropertyResponse> getAllProperties(Pageable pageable) {
        return propertyRepository.findByAvailableTrue(pageable)
                .map(this::mapToPropertyResponse);
    }

    @Override
    public List<PropertyResponse> getAgentProperties(Long agentId) {
        return propertyRepository.findByAgentId(agentId)
                .stream()
                .map(this::mapToPropertyResponse)
                .collect(Collectors.toList());
    }

    @Override
    public Page<PropertyResponse> searchProperties(String city, PropertyType propertyType, 
                                                    Double minPrice, Double maxPrice, Integer bhk, Pageable pageable) {
        return propertyRepository.searchProperties(city, propertyType, minPrice, maxPrice, bhk, pageable)
                .map(this::mapToPropertyResponse);
    }

    @Override
    public void deleteProperty(Long id, Long agentId) {
        log.info("Deleting property: {} for agent: {}", id, agentId);

        Property property = propertyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found"));

        // Verify agent ownership
        if (!property.getAgent().getId().equals(agentId)) {
            throw new BadRequestException("You can only delete your own properties");
        }

        // Delete thumbnail
        if (property.getThumbnailUrl() != null) {
            fileStorageService.deleteFile(property.getThumbnailUrl());
        }

        // Delete all images
        List<PropertyImage> images = propertyImageRepository.findByPropertyIdOrderByDisplayOrder(id);
        for (PropertyImage image : images) {
            fileStorageService.deleteFile(image.getImageKey());
        }
        propertyImageRepository.deleteByPropertyId(id);

        // Delete property
        propertyRepository.deleteById(id);
        log.info("Property deleted successfully: {}", id);
    }

    @Override
    public void uploadPropertyImages(Long propertyId, List<MultipartFile> images) {
        log.info("Uploading {} images for property: {}", images.size(), propertyId);

        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found"));

        List<PropertyImage> propertyImages = property.getId() == null ? 
                List.of() : 
                propertyImageRepository.findByPropertyIdOrderByDisplayOrder(propertyId);

        int maxOrder = propertyImages.isEmpty() ? 0 : propertyImages.size();

        for (int i = 0; i < images.size(); i++) {
            MultipartFile image = images.get(i);
            FileValidationUtil.validateImage(image);

            String imageUrl = fileStorageService.uploadFile(image, "properties/images");
            String imageKey = imageUrl;

            PropertyImage propertyImage = PropertyImage.builder()
                    .property(property)
                    .imageUrl(imageUrl)
                    .imageKey(imageKey)
                    .mediaType(MediaType.IMAGE)
                    .displayOrder(maxOrder + i + 1)
                    .build();

            propertyImageRepository.save(propertyImage);
        }

        log.info("Images uploaded successfully for property: {}", propertyId);
    }

    @Override
    public void uploadPropertyVideo(Long propertyId, MultipartFile video) {
        log.info("Uploading video for property: {}", propertyId);

        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found"));

        FileValidationUtil.validateVideo(video);

        String videoUrl = fileStorageService.uploadFile(video, "properties/videos");

        PropertyImage propertyVideo = PropertyImage.builder()
                .property(property)
                .imageUrl(videoUrl)
                .imageKey(videoUrl)
                .mediaType(MediaType.VIDEO)
                .displayOrder(999)
                .build();

        propertyImageRepository.save(propertyVideo);
        log.info("Video uploaded successfully for property: {}", propertyId);
    }

    private PropertyResponse mapToPropertyResponse(Property property) {
        return PropertyResponse.builder()
                .id(property.getId())
                .title(property.getTitle())
                .description(property.getDescription())
                .address(property.getAddress())
                .city(property.getCity())
                .state(property.getState())
                .zipCode(property.getZipCode())
                .country(property.getCountry())
                .latitude(property.getLatitude())
                .longitude(property.getLongitude())
                .price(property.getPrice())
                .propertyType(property.getPropertyType().name())
                .bhk(property.getBhk())
                .areaInSqFt(property.getAreaInSqFt())
                .bathrooms(property.getBathrooms())
                .parking(property.getParking())
                .furnished(property.getFurnished())
                .amenities(property.getAmenities())
                .agent(mapToUserResponse(property.getAgent()))
                .available(property.getAvailable())
                .thumbnailUrl(property.getThumbnailUrl())
                .createdAt(property.getCreatedAt())
                .updatedAt(property.getUpdatedAt())
                .build();
    }

    private UserResponse mapToUserResponse(com.propertymanagement.entity.User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .phone(user.getPhone())
                .profileImageUrl(user.getProfileImageUrl())
                .role(user.getRole().name())
                .build();
    }
}
