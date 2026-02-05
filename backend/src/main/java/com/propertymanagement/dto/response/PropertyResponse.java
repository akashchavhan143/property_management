package com.propertymanagement.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PropertyResponse {

    private Long id;

    private String title;

    private String description;

    private String address;

    private String city;

    private String state;

    private String zipCode;

    private String country;

    private Double latitude;

    private Double longitude;

    private Double price;

    private String propertyType;

    private Integer bhk;

    private Double areaInSqFt;

    private Integer bathrooms;

    private Boolean parking;

    private Boolean furnished;

    private String amenities;

    private UserResponse agent;

    private Boolean available;

    private String thumbnailUrl;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
