
package com.realestate.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.realestate.entity.Location;

public interface LocationRepository extends JpaRepository<Location, Long> {

    // Get all cities (locations without a parent)
    List<Location> findByParentIsNull();

    // Get areas belonging to a particular city
    List<Location> findByParentId(Long parentId);

    // Get all active locations
    List<Location> findByActiveTrue();

    // Get only active cities
    List<Location> findByParentIsNullAndActiveTrue();

    // Check whether a location with the same name already exists
    boolean existsByNameIgnoreCaseAndParentId(String name, Long parentId);

    // Get active areas and load their parent city simultaneously
    @EntityGraph(attributePaths = "parent")
    List<Location> findByActiveTrueAndParentIsNotNull();
}
