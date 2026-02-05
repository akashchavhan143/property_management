package com.propertymanagement.controller;

import com.propertymanagement.dto.request.InquiryRequest;
import com.propertymanagement.dto.response.InquiryResponse;
import com.propertymanagement.service.InquiryService;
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

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/inquiries")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class InquiryController {

    private final InquiryService inquiryService;

    @PostMapping("/submit/{propertyId}")
    public ResponseEntity<InquiryResponse> submitInquiry(
            @PathVariable Long propertyId,
            @Valid @RequestBody InquiryRequest request,
            Authentication authentication
    ) {
        log.info("Submit inquiry request for property id: {}", propertyId);
        Long buyerId = authentication != null ? getBuyerId(authentication) : null;
        InquiryResponse response = inquiryService.submitInquiry(propertyId, request, buyerId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<InquiryResponse> getInquiry(@PathVariable Long id) {
        log.info("Get inquiry request for id: {}", id);
        InquiryResponse response = inquiryService.getInquiry(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/agent/leads")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<Page<InquiryResponse>> getAgentInquiries(
            Authentication authentication,
            Pageable pageable
    ) {
        log.info("Get agent inquiries request");
        Long agentId = getAgentId(authentication);
        Page<InquiryResponse> response = inquiryService.getAgentInquiries(agentId, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/buyer/inquiries")
    @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<List<InquiryResponse>> getBuyerInquiries(Authentication authentication) {
        log.info("Get buyer inquiries request");
        Long buyerId = getBuyerId(authentication);
        List<InquiryResponse> response = inquiryService.getBuyerInquiries(buyerId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<InquiryResponse> updateInquiryStatus(
            @PathVariable Long id,
            @RequestParam String status,
            Authentication authentication
    ) {
        log.info("Update inquiry status request for id: {}", id);
        Long agentId = getAgentId(authentication);
        InquiryResponse response = inquiryService.updateInquiryStatus(id, status, agentId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/contact")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<InquiryResponse> markAsContacted(
            @PathVariable Long id,
            Authentication authentication
    ) {
        log.info("Mark inquiry as contacted request for id: {}", id);
        Long agentId = getAgentId(authentication);
        InquiryResponse response = inquiryService.markAsContacted(id, agentId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<Map<String, String>> deleteInquiry(@PathVariable Long id) {
        log.info("Delete inquiry request for id: {}", id);
        inquiryService.deleteInquiry(id);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Inquiry deleted successfully");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/agent/leads-count")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<Map<String, Long>> getNewLeadsCount(Authentication authentication) {
        log.info("Get new leads count request");
        Long agentId = getAgentId(authentication);
        long count = inquiryService.getNewLeadsCount(agentId);

        Map<String, Long> response = new HashMap<>();
        response.put("newLeadsCount", count);
        return ResponseEntity.ok(response);
    }

    private Long getAgentId(Authentication authentication) {
        // This should be extracted from JWT token in real implementation
        return 1L; // Placeholder
    }

    private Long getBuyerId(Authentication authentication) {
        // This should be extracted from JWT token in real implementation
        return 1L; // Placeholder
    }
}
