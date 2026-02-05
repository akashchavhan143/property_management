package com.propertymanagement.service.impl;

import com.propertymanagement.dto.request.InquiryRequest;
import com.propertymanagement.dto.response.InquiryResponse;
import com.propertymanagement.entity.Inquiry;
import com.propertymanagement.entity.InquiryStatus;
import com.propertymanagement.entity.Property;
import com.propertymanagement.entity.User;
import com.propertymanagement.exception.BadRequestException;
import com.propertymanagement.exception.ResourceNotFoundException;
import com.propertymanagement.repository.InquiryRepository;
import com.propertymanagement.repository.PropertyRepository;
import com.propertymanagement.repository.UserRepository;
import com.propertymanagement.service.InquiryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class InquiryServiceImpl implements InquiryService {

    private final InquiryRepository inquiryRepository;

    private final PropertyRepository propertyRepository;

    private final UserRepository userRepository;

    @Override
    public InquiryResponse submitInquiry(Long propertyId, InquiryRequest request, Long buyerId) {
        log.info("Submitting inquiry for property: {}", propertyId);

        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found"));

        User buyer = null;
        if (buyerId != null) {
            buyer = userRepository.findById(buyerId)
                    .orElseThrow(() -> new ResourceNotFoundException("Buyer not found"));
        }

        Inquiry inquiry = Inquiry.builder()
                .property(property)
                .buyer(buyer)
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .message(request.getMessage())
                .status(InquiryStatus.NEW)
                .contacted(false)
                .build();

        Inquiry savedInquiry = inquiryRepository.save(inquiry);
        log.info("Inquiry submitted successfully with id: {}", savedInquiry.getId());

        return mapToInquiryResponse(savedInquiry);
    }

    @Override
    public InquiryResponse getInquiry(Long id) {
        Inquiry inquiry = inquiryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inquiry not found"));
        return mapToInquiryResponse(inquiry);
    }

    @Override
    public Page<InquiryResponse> getAgentInquiries(Long agentId, Pageable pageable) {
        return inquiryRepository.findByPropertyAgentId(agentId, pageable)
                .map(this::mapToInquiryResponse);
    }

    @Override
    public List<InquiryResponse> getBuyerInquiries(Long buyerId) {
        return inquiryRepository.findByBuyerId(buyerId)
                .stream()
                .map(this::mapToInquiryResponse)
                .collect(Collectors.toList());
    }

    @Override
    public InquiryResponse updateInquiryStatus(Long id, String status, Long agentId) {
        log.info("Updating inquiry: {} status to: {}", id, status);

        Inquiry inquiry = inquiryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inquiry not found"));

        // Verify agent ownership
        if (!inquiry.getProperty().getAgent().getId().equals(agentId)) {
            throw new BadRequestException("You can only update inquiries for your properties");
        }

        inquiry.setStatus(InquiryStatus.valueOf(status.toUpperCase()));
        Inquiry updatedInquiry = inquiryRepository.save(inquiry);

        log.info("Inquiry status updated successfully: {}", id);

        return mapToInquiryResponse(updatedInquiry);
    }

    @Override
    public InquiryResponse markAsContacted(Long id, Long agentId) {
        log.info("Marking inquiry: {} as contacted", id);

        Inquiry inquiry = inquiryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inquiry not found"));

        // Verify agent ownership
        if (!inquiry.getProperty().getAgent().getId().equals(agentId)) {
            throw new BadRequestException("You can only update inquiries for your properties");
        }

        inquiry.setContacted(true);
        Inquiry updatedInquiry = inquiryRepository.save(inquiry);

        log.info("Inquiry marked as contacted: {}", id);

        return mapToInquiryResponse(updatedInquiry);
    }

    @Override
    public void deleteInquiry(Long id) {
        log.info("Deleting inquiry: {}", id);

        Inquiry inquiry = inquiryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inquiry not found"));

        inquiryRepository.deleteById(id);
        log.info("Inquiry deleted successfully: {}", id);
    }

    @Override
    public long getNewLeadsCount(Long agentId) {
        return inquiryRepository.countByStatusAndPropertyAgentId(InquiryStatus.NEW, agentId);
    }

    private InquiryResponse mapToInquiryResponse(Inquiry inquiry) {
        return InquiryResponse.builder()
                .id(inquiry.getId())
                .propertyId(inquiry.getProperty().getId())
                .propertyTitle(inquiry.getProperty().getTitle())
                .buyerId(inquiry.getBuyer() != null ? inquiry.getBuyer().getId() : null)
                .name(inquiry.getName())
                .email(inquiry.getEmail())
                .phone(inquiry.getPhone())
                .message(inquiry.getMessage())
                .status(inquiry.getStatus().name())
                .contacted(inquiry.getContacted())
                .createdAt(inquiry.getCreatedAt())
                .updatedAt(inquiry.getUpdatedAt())
                .build();
    }
}
