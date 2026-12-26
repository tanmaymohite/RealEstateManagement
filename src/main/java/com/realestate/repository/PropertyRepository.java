
package com.realestate.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.realestate.entity.Property;

public interface PropertyRepository extends JpaRepository<Property, Long> {

	// Get all properties with location, parent city and category
	@Override
	@EntityGraph(attributePaths = { "location", "location.parent", "category" })
	List<Property> findAll();

	// Get one property with location, parent city and category
	@Override
	@EntityGraph(attributePaths = { "location", "location.parent", "category" })
	Optional<Property> findById(Long id);

	// Get properties by status
	@EntityGraph(attributePaths = { "location", "location.parent", "category" })
	List<Property> findByStatus(String status);

	// Get properties by purpose (BUY or RENT)
	@EntityGraph(attributePaths = { "location", "category" })
	List<Property> findByPropertyFor(String propertyFor);

	// Get properties by location
	@EntityGraph(attributePaths = { "location", "category" })
	List<Property> findByLocationId(Long locationId);
	
	
	// Check whether any property uses this location
	boolean existsByLocationId(Long locationId);

	// Get properties by category
	@EntityGraph(attributePaths = { "location", "category" })
	List<Property> findByCategoryId(Long categoryId);

	// Get featured properties
	// Get featured and available properties for customer homepage
	@EntityGraph(attributePaths = { "location", "location.parent", "category" })
	List<Property> findByFeaturedTrueAndStatusOrderByCreatedAtDesc(String status);

	// Check whether property code already exists
	boolean existsByPropertyCode(String propertyCode);

	// Search available properties with optional filters and sorting
	@Query("""
			SELECT p FROM Property p
			WHERE p.status = 'AVAILABLE'

			AND (:propertyFor IS NULL
			     OR p.propertyFor = :propertyFor)

			AND (:categoryId IS NULL
			     OR p.category.id = :categoryId)

			AND (:locationId IS NULL
			     OR p.location.id = :locationId
			     OR p.location.parent.id = :locationId)

			AND (:minPrice IS NULL
			     OR p.price >= :minPrice)

			AND (:maxPrice IS NULL
			     OR p.price <= :maxPrice)

			AND (
			    :bedrooms IS NULL
			    OR (:bedrooms = 5 AND p.bedrooms >= 5)
			    OR (:bedrooms < 5 AND p.bedrooms = :bedrooms)
			)

			ORDER BY
			    CASE WHEN :sortBy = 'PRICE_LOW'
			         THEN p.price END ASC,

			    CASE WHEN :sortBy = 'PRICE_HIGH'
			         THEN p.price END DESC,

			    p.createdAt DESC
			""")
	@EntityGraph(attributePaths = { "location", "location.parent", "category" })
	List<Property> searchProperties(@Param("propertyFor") String propertyFor, @Param("categoryId") Long categoryId,
			@Param("locationId") Long locationId, @Param("minPrice") BigDecimal minPrice,
			@Param("maxPrice") BigDecimal maxPrice, @Param("bedrooms") Integer bedrooms,
			@Param("sortBy") String sortBy);
	
	// Count properties by status (AVAILABLE, SOLD, RENTED)
	long countByStatus(String status);
}
