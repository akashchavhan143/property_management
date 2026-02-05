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
public class InquiryResponse {

    private Long id;

    private Long propertyId;

    private String propertyTitle;

    private Long buyerId;

    private String name;

    private String email;

    private String phone;

    private String message;

    private String status;

    private Boolean contacted;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
