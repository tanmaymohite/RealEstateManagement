
package com.realestate.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.realestate.entity.Enquiry;

public interface EnquiryRepository extends JpaRepository<Enquiry, Long> {

    // Get all enquiries with their associated properties
    @EntityGraph(attributePaths = {"property"})
    List<Enquiry> findAllByOrderByCreatedAtDesc();

    // Find enquiries belonging to a particular property
    List<Enquiry> findByPropertyId(Long propertyId);

    // Count enquiries by status
    long countByStatus(String status);
}
