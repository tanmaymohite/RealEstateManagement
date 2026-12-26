
package com.realestate.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.realestate.entity.Category;
import com.realestate.entity.Location;
import com.realestate.entity.Property;
import com.realestate.repository.CategoryRepository;
import com.realestate.repository.LocationRepository;
import com.realestate.repository.PropertyRepository;

@Service
public class PropertyService {

	private final PropertyRepository propertyRepository;
	private final LocationRepository locationRepository;
	private final CategoryRepository categoryRepository;
	private final PropertyImageService propertyImageService;

	public PropertyService(PropertyRepository propertyRepository, LocationRepository locationRepository,
			CategoryRepository categoryRepository, PropertyImageService propertyImageService) {

		this.propertyRepository = propertyRepository;
		this.locationRepository = locationRepository;
		this.categoryRepository = categoryRepository;
		this.propertyImageService = propertyImageService;
	}

	// Get all properties
	public List<Property> getAllProperties() {
		return propertyRepository.findAll();
	}

	// Get property by ID
	public Property getPropertyById(Long id) {
		return propertyRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Property not found"));
	}

	// Get featured and available properties for customer homepage
	public List<Property> getFeaturedProperties() {
		return propertyRepository.findByFeaturedTrueAndStatusOrderByCreatedAtDesc("AVAILABLE");
	}

	// Search properties using customer filters and sorting
	public List<Property> searchProperties(String propertyFor, Long categoryId, Long locationId, BigDecimal minPrice,
			BigDecimal maxPrice, Integer bedrooms, String sortBy) {

		// Default sorting
		if (sortBy == null || sortBy.isBlank()) {
			sortBy = "NEWEST";
		}

		// Validate sorting option
		if (!List.of("NEWEST", "PRICE_LOW", "PRICE_HIGH").contains(sortBy)) {
			sortBy = "NEWEST";
		}

		return propertyRepository.searchProperties(propertyFor, categoryId, locationId, minPrice, maxPrice, bedrooms,
				sortBy);
	}

	// Create new property
	@Transactional
	public Property createProperty(String title, String description, BigDecimal price, String propertyFor,
			Integer bedrooms, Integer bathrooms, Integer balconies, BigDecimal areaSqft, String furnishingStatus,
			Long locationId, Long categoryId, boolean featured) {

		validatePropertyDetails(title, price, propertyFor, bedrooms, bathrooms, balconies, areaSqft);

		Location location = getValidLocation(locationId);
		Category category = getValidCategory(categoryId);

		Property property = new Property();

		property.setPropertyCode("RE-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());

		property.setTitle(title.trim());
		property.setDescription(description);
		property.setPrice(price);
		property.setPropertyFor(propertyFor);
		property.setStatus("AVAILABLE");
		property.setBedrooms(bedrooms);
		property.setBathrooms(bathrooms);
		property.setBalconies(balconies);
		property.setAreaSqft(areaSqft);
		property.setFurnishingStatus(furnishingStatus);
		property.setFeatured(featured);
		property.setLocation(location);
		property.setCategory(category);

		return propertyRepository.save(property);
	}

	// Update existing property details
	@Transactional
	public Property updateProperty(Long id, String title, String description, BigDecimal price, String propertyFor,
			Integer bedrooms, Integer bathrooms, Integer balconies, BigDecimal areaSqft, String furnishingStatus,
			Long locationId, Long categoryId, boolean featured) {

		Property property = getPropertyById(id);

		validatePropertyDetails(title, price, propertyFor, bedrooms, bathrooms, balconies, areaSqft);

		Location location = getValidLocation(locationId);
		Category category = getValidCategory(categoryId);

		// A SOLD property cannot be changed to RENT
		if ("SOLD".equals(property.getStatus()) && "RENT".equals(propertyFor)) {

			throw new IllegalArgumentException("A sold property cannot be changed to a rental property.");
		}

		// A RENTED property cannot be changed to BUY
		if ("RENTED".equals(property.getStatus()) && "BUY".equals(propertyFor)) {

			throw new IllegalArgumentException("A rented property cannot be changed to a sale property.");
		}

		property.setTitle(title.trim());
		property.setDescription(description);
		property.setPrice(price);
		property.setPropertyFor(propertyFor);
		property.setBedrooms(bedrooms);
		property.setBathrooms(bathrooms);
		property.setBalconies(balconies);
		property.setAreaSqft(areaSqft);
		property.setFurnishingStatus(furnishingStatus);
		property.setLocation(location);
		property.setCategory(category);
		property.setFeatured(featured);

		return propertyRepository.save(property);
	}

	// Update property status
	@Transactional
	public Property updatePropertyStatus(Long id, String status) {

		if (!"AVAILABLE".equals(status) && !"SOLD".equals(status) && !"RENTED".equals(status)) {

			throw new IllegalArgumentException("Invalid property status");
		}

		Property property = getPropertyById(id);

		if ("SOLD".equals(status) && !"BUY".equals(property.getPropertyFor())) {

			throw new IllegalArgumentException("Only properties for sale can be marked as sold");
		}

		if ("RENTED".equals(status) && !"RENT".equals(property.getPropertyFor())) {

			throw new IllegalArgumentException("Only rental properties can be marked as rented");
		}

		property.setStatus(status);

		return propertyRepository.save(property);
	}

	// Delete property and all its images
	@Transactional
	public void deleteProperty(Long id) {

		Property property = propertyRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Property not found"));

		// Delete associated images and database records
		propertyImageService.deleteImagesByProperty(id);

		// Delete property record
		propertyRepository.delete(property);
	}

	// Validate common property details
	private void validatePropertyDetails(String title, BigDecimal price, String propertyFor, Integer bedrooms,
			Integer bathrooms, Integer balconies, BigDecimal areaSqft) {

		if (title == null || title.trim().isEmpty()) {
			throw new IllegalArgumentException("Property title cannot be empty");
		}

		if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
			throw new IllegalArgumentException("Price must be greater than zero");
		}

		if (areaSqft == null || areaSqft.compareTo(BigDecimal.ZERO) <= 0) {
			throw new IllegalArgumentException("Property area must be greater than zero");
		}

		if (!"BUY".equals(propertyFor) && !"RENT".equals(propertyFor)) {

			throw new IllegalArgumentException("Property purpose must be BUY or RENT");
		}

		if (bedrooms == null || bedrooms < 0 || bathrooms == null || bathrooms < 0 || balconies == null
				|| balconies < 0) {

			throw new IllegalArgumentException("Room counts cannot be negative");
		}
	}

	// Get and validate active area
	private Location getValidLocation(Long locationId) {

		Location location = locationRepository.findById(locationId)
				.orElseThrow(() -> new IllegalArgumentException("Location not found"));

		if (!location.isActive() || location.getParent() == null) {
			throw new IllegalArgumentException("Select an active area, not a city");
		}

		if (!location.getParent().isActive()) {
			throw new IllegalArgumentException("The parent city is inactive");
		}

		return location;
	}

	// Get and validate active category
	private Category getValidCategory(Long categoryId) {

		Category category = categoryRepository.findById(categoryId)
				.orElseThrow(() -> new IllegalArgumentException("Category not found"));

		if (!category.isActive()) {
			throw new IllegalArgumentException("Selected category is inactive");
		}

		return category;
	}

	// Count all properties
	public long countAllProperties() {
		return propertyRepository.count();
	}

	// Count properties by status
	public long countPropertiesByStatus(String status) {
		return propertyRepository.countByStatus(status);
	}
}
