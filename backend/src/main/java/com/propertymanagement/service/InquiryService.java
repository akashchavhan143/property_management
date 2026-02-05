package com.propertymanagement.service;

import com.propertymanagement.dto.request.InquiryRequest;
import com.propertymanagement.dto.response.InquiryResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface InquiryService {

    InquiryResponse submitInquiry(Long propertyId, InquiryRequest request, Long buyerId);

    InquiryResponse getInquiry(Long id);

    Page<InquiryResponse> getAgentInquiries(Long agentId, Pageable pageable);

    List<InquiryResponse> getBuyerInquiries(Long buyerId);

    InquiryResponse updateInquiryStatus(Long id, String status, Long agentId);

    InquiryResponse markAsContacted(Long id, Long agentId);

    void deleteInquiry(Long id);

    long getNewLeadsCount(Long agentId);
}
