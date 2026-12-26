
package com.realestate.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.realestate.entity.PropertyImage;

public interface PropertyImageRepository
        extends JpaRepository<PropertyImage, Long> {

    // Get all images belonging to a property
    List<PropertyImage> findByPropertyId(Long propertyId);

    // Get the primary image of a property
    Optional<PropertyImage> findByPropertyIdAndPrimaryTrue(Long propertyId);

    // Delete all images belonging to a property
    void deleteByPropertyId(Long propertyId);

}
