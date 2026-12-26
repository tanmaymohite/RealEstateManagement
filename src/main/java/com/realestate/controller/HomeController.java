
package com.realestate.controller;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.realestate.entity.Property;
import com.realestate.service.CategoryService;
import com.realestate.service.LocationService;
import com.realestate.service.PropertyImageService;
import com.realestate.service.PropertyService;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class HomeController {

	private final PropertyService propertyService;
	private final PropertyImageService propertyImageService;
	private final CategoryService categoryService;
	private final LocationService locationService;

	public HomeController(PropertyService propertyService, PropertyImageService propertyImageService,
			CategoryService categoryService, LocationService locationService) {

		this.propertyService = propertyService;
		this.propertyImageService = propertyImageService;
		this.categoryService = categoryService;
		this.locationService = locationService;
	}


	// Customer homepage - Featured Properties
	@GetMapping("/")
	public String home(Model model) {

	    List<Property> properties = propertyService.getFeaturedProperties();

	    addPrimaryImages(properties, model);

	    model.addAttribute("featuredProperties", properties);

	    return "customer/home";
	}


	// Customer property search with sorting
	@GetMapping("/properties")
	public String searchProperties(

			@RequestParam(required = false) String propertyFor, @RequestParam(required = false) Long categoryId,
			@RequestParam(required = false) Long locationId, @RequestParam(required = false) BigDecimal minPrice,
			@RequestParam(required = false) BigDecimal maxPrice, @RequestParam(required = false) Integer bedrooms,
			@RequestParam(required = false) String sortBy,

			Model model) {

		List<Property> properties = propertyService.searchProperties(propertyFor, categoryId, locationId, minPrice,
				maxPrice, bedrooms, sortBy);

		model.addAttribute("properties", properties);

		model.addAttribute("categories", categoryService.getActiveCategories());
		model.addAttribute("locations", locationService.getActiveAreas());

		model.addAttribute("propertyFor", propertyFor);
		model.addAttribute("categoryId", categoryId);
		model.addAttribute("locationId", locationId);
		model.addAttribute("minPrice", minPrice);
		model.addAttribute("maxPrice", maxPrice);
		model.addAttribute("bedrooms", bedrooms);
		model.addAttribute("sortBy", sortBy);

		addPrimaryImages(properties, model);

		return "customer/properties";
	}

	// Load primary images for property cards
	private void addPrimaryImages(List<Property> properties, Model model) {

		Map<Long, String> primaryImages = new HashMap<>();

		for (Property property : properties) {

			String imagePath = propertyImageService.getPrimaryImagePath(property.getId());

			if (imagePath != null) {
				primaryImages.put(property.getId(), imagePath);
			}
		}

		model.addAttribute("primaryImages", primaryImages);
	}

	// Customer property details page

	// Customer property details page
	@GetMapping("/property/{id}")
	public String propertyDetails(@PathVariable Long id, Model model) {

		Property property = propertyService.getPropertyById(id);

		model.addAttribute("property", property);

		model.addAttribute("primaryImage", propertyImageService.getPrimaryImagePath(id));

		// Get all images belonging to this property
		model.addAttribute("propertyImages", propertyImageService.getImagesByProperty(id));

		return "customer/property-details";
	}

}
