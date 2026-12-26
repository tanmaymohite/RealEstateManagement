
package com.realestate.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.realestate.entity.Property;
import com.realestate.entity.SiteVisit;
import com.realestate.repository.SiteVisitRepository;

@Service
public class SiteVisitService {

	private final SiteVisitRepository siteVisitRepository;
	private final PropertyService propertyService;

	public SiteVisitService(SiteVisitRepository siteVisitRepository, PropertyService propertyService) {

		this.siteVisitRepository = siteVisitRepository;
		this.propertyService = propertyService;
	}

	// Create a new site visit request
	public SiteVisit createSiteVisit(Long propertyId, String customerName, String phone, String email,
			LocalDateTime visitDateTime) {

		if (customerName == null || customerName.isBlank()) {
			throw new IllegalArgumentException("Customer name is required.");
		}

		if (customerName.trim().length() > 100) {
			throw new IllegalArgumentException("Customer name cannot exceed 100 characters.");
		}

		if (phone == null || phone.isBlank()) {
			throw new IllegalArgumentException("Phone number is required.");
		}

		if (phone.trim().length() > 20) {
			throw new IllegalArgumentException("Phone number cannot exceed 20 characters.");
		}

		if (email != null && email.trim().length() > 150) {
			throw new IllegalArgumentException("Email cannot exceed 150 characters.");
		}

		if (visitDateTime == null || !visitDateTime.isAfter(LocalDateTime.now())) {
			throw new IllegalArgumentException("Please select a future visit date and time.");
		}

		Property property = propertyService.getPropertyById(propertyId);

		if (!"AVAILABLE".equals(property.getStatus())) {
			throw new IllegalArgumentException("Site visits can only be booked for available properties.");
		}

		SiteVisit siteVisit = new SiteVisit();

		siteVisit.setCustomerName(customerName.trim());
		siteVisit.setPhone(phone.trim());
		siteVisit.setEmail(email == null || email.isBlank() ? null : email.trim());
		siteVisit.setVisitDateTime(visitDateTime);
		siteVisit.setStatus("PENDING");
		siteVisit.setProperty(property);

		return siteVisitRepository.save(siteVisit);
	}

	// Get all site visits
	@Transactional(readOnly = true)
	public List<SiteVisit> getAllSiteVisits() {
		return siteVisitRepository.findAllByOrderByCreatedAtDesc();
	}

	// Get visits for a particular property
	public List<SiteVisit> getSiteVisitsByProperty(Long propertyId) {
		return siteVisitRepository.findByPropertyId(propertyId);
	}

	// Update site visit status
	public void updateSiteVisitStatus(Long id, String status) {

		if (status == null || !List.of("PENDING", "APPROVED", "REJECTED", "COMPLETED").contains(status)) {
			throw new IllegalArgumentException("Invalid site visit status.");
		}

		SiteVisit siteVisit = siteVisitRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Site visit not found."));

		siteVisit.setStatus(status);
		siteVisitRepository.save(siteVisit);
	}

	// Count visits by status
	public long countSiteVisitsByStatus(String status) {
		return siteVisitRepository.countByStatus(status);
	}

	// Count all site visits
	public long countAllSiteVisits() {
		return siteVisitRepository.count();
	}
}
