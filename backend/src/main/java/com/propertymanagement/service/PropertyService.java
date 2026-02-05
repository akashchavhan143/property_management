package com.propertymanagement.service;

import com.propertymanagement.dto.request.PropertyRequest;
import com.propertymanagement.dto.response.PropertyResponse;
import com.propertymanagement.entity.PropertyType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface PropertyService {

    PropertyResponse createProperty(PropertyRequest request, Long agentId, MultipartFile thumbnail);

    PropertyResponse updateProperty(Long id, PropertyRequest request, Long agentId, MultipartFile thumbnail);

    PropertyResponse getPropertyById(Long id);

    Page<PropertyResponse> getAllProperties(Pageable pageable);

    List<PropertyResponse> getAgentProperties(Long agentId);

    Page<PropertyResponse> searchProperties(String city, PropertyType propertyType, 
                                             Double minPrice, Double maxPrice, Integer bhk, Pageable pageable);

    void deleteProperty(Long id, Long agentId);

    void uploadPropertyImages(Long propertyId, List<MultipartFile> images);

    void uploadPropertyVideo(Long propertyId, MultipartFile video);
}
