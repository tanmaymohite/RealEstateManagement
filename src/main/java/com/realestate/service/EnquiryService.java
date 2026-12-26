
package com.realestate.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.realestate.entity.Enquiry;
import com.realestate.entity.Property;
import com.realestate.repository.EnquiryRepository;

@Service
public class EnquiryService {

    private final EnquiryRepository enquiryRepository;
    private final PropertyService propertyService;

    public EnquiryService(
            EnquiryRepository enquiryRepository,
            PropertyService propertyService) {

        this.enquiryRepository = enquiryRepository;
        this.propertyService = propertyService;
    }

    // Submit a new customer enquiry
    @Transactional
    public Enquiry createEnquiry(
            Long propertyId,
            String customerName,
            String phone,
            String email,
            String message) {

        if (customerName == null || customerName.isBlank()) {
            throw new IllegalArgumentException(
                    "Customer name is required.");
        }

        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException(
                    "Phone number is required.");
        }

        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException(
                    "Enquiry message is required.");
        }

        if (customerName.trim().length() > 100) {
            throw new IllegalArgumentException(
                    "Customer name cannot exceed 100 characters.");
        }

        if (phone.trim().length() > 20) {
            throw new IllegalArgumentException(
                    "Phone number cannot exceed 20 characters.");
        }

        if (email != null && email.length() > 150) {
            throw new IllegalArgumentException(
                    "Email cannot exceed 150 characters.");
        }

        Property property = propertyService.getPropertyById(propertyId);

        if (!"AVAILABLE".equals(property.getStatus())) {
            throw new IllegalArgumentException(
                    "Enquiries are not accepted for unavailable properties.");
        }

        Enquiry enquiry = new Enquiry();

        enquiry.setCustomerName(customerName.trim());
        enquiry.setPhone(phone.trim());
        enquiry.setEmail(
                email == null || email.isBlank() ? null : email.trim()
        );
        enquiry.setMessage(message.trim());
        enquiry.setStatus("NEW");
        enquiry.setProperty(property);

        return enquiryRepository.save(enquiry);
    }

    // Get all enquiries - latest first
    public List<Enquiry> getAllEnquiries() {
        return enquiryRepository.findAllByOrderByCreatedAtDesc();
    }

    // Get enquiries for a particular property
    public List<Enquiry> getEnquiriesByProperty(Long propertyId) {
        return enquiryRepository.findByPropertyId(propertyId);
    }

    // Update enquiry status
    @Transactional
    public Enquiry updateEnquiryStatus(Long enquiryId, String status) {

        if (!List.of("NEW", "CONTACTED", "CLOSED").contains(status)) {
            throw new IllegalArgumentException(
                    "Invalid enquiry status.");
        }

        Enquiry enquiry = enquiryRepository.findById(enquiryId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Enquiry not found."));

        enquiry.setStatus(status);

        return enquiryRepository.save(enquiry);
    }

    // Count enquiries by status
    public long countEnquiriesByStatus(String status) {
        return enquiryRepository.countByStatus(status);
    }
 // Count all enquiries
    public long countAllEnquiries() {
        return enquiryRepository.count();
    }
}
