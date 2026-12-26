
package com.realestate.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.realestate.entity.SiteVisit;

public interface SiteVisitRepository extends JpaRepository<SiteVisit, Long> {

    // Get all site visits with their associated properties
    @EntityGraph(attributePaths = {
        "property",
        "property.location",
        "property.location.parent",
        "property.category"
    })
    List<SiteVisit> findAllByOrderByCreatedAtDesc();

    // Get site visits for a particular property
    List<SiteVisit> findByPropertyId(Long propertyId);

    // Count visits by status
    long countByStatus(String status);
}
