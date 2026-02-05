package com.propertymanagement.repository;

import com.propertymanagement.entity.Inquiry;
import com.propertymanagement.entity.InquiryStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InquiryRepository extends JpaRepository<Inquiry, Long> {

    List<Inquiry> findByPropertyId(Long propertyId);

    Page<Inquiry> findByPropertyAgentId(Long agentId, Pageable pageable);

    List<Inquiry> findByStatus(InquiryStatus status);

    List<Inquiry> findByBuyerId(Long buyerId);

    long countByStatusAndPropertyAgentId(InquiryStatus status, Long agentId);
}
