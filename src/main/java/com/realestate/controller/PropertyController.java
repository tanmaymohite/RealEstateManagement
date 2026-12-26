
package com.realestate.controller;

import org.springframework.stereotype.Controller;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.realestate.service.CategoryService;
import com.realestate.service.LocationService;
import com.realestate.service.PropertyService;

import org.springframework.web.bind.annotation.PathVariable;

@Controller
@RequestMapping("/admin/properties")
public class PropertyController {

    private final PropertyService propertyService;
    private final LocationService locationService;
    private final CategoryService categoryService;

    public PropertyController(
            PropertyService propertyService,
            LocationService locationService,
            CategoryService categoryService) {

        this.propertyService = propertyService;
        this.locationService = locationService;
        this.categoryService = categoryService;
    }

    @GetMapping
    public String properties(Model model) {

        model.addAttribute(
                "properties",
                propertyService.getAllProperties());

        return "admin/properties";
    }

    @GetMapping("/add")
    public String addPropertyForm(Model model) {

    	model.addAttribute("locations", locationService.getActiveAreas());

        model.addAttribute(
                "categories",
                categoryService.getActiveCategories());

        return "admin/add-property";
    }

    @PostMapping("/add")
    public String saveProperty(
            @RequestParam String title,
            @RequestParam(required = false) String description,
            @RequestParam java.math.BigDecimal price,
            @RequestParam String propertyFor,
            @RequestParam Integer bedrooms,
            @RequestParam Integer bathrooms,
            @RequestParam Integer balconies,
            @RequestParam java.math.BigDecimal areaSqft,
            @RequestParam(required = false) String furnishingStatus,
            @RequestParam Long locationId,
            @RequestParam Long categoryId,
            @RequestParam(defaultValue = "false") boolean featured,
            RedirectAttributes redirectAttributes) {

        try {

            propertyService.createProperty(
                    title,
                    description,
                    price,
                    propertyFor,
                    bedrooms,
                    bathrooms,
                    balconies,
                    areaSqft,
                    furnishingStatus,
                    locationId,
                    categoryId,
                    featured
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Property added successfully!");

            return "redirect:/admin/properties";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage());

            return "redirect:/admin/properties/add";
        }
    }

    @PostMapping("/update-status")
    public String updateStatus(
            @RequestParam Long id,
            @RequestParam String status,
            RedirectAttributes redirectAttributes) {

        try {

            propertyService.updatePropertyStatus(id, status);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Property status updated successfully!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage());
        }

        return "redirect:/admin/properties";
    }
    

    // Open Edit Property form
    @GetMapping("/edit/{id}")
    public String editPropertyForm(
            @PathVariable Long id,
            Model model) {

        model.addAttribute("property",
                propertyService.getPropertyById(id));

        model.addAttribute("locations",
                locationService.getActiveAreas());

        model.addAttribute("categories",
                categoryService.getActiveCategories());

        return "admin/edit-property";
    }

    // Save updated property details
    @PostMapping("/edit/{id}")
    public String updateProperty(
            @PathVariable Long id,
            @RequestParam String title,
            @RequestParam(required = false) String description,
            @RequestParam java.math.BigDecimal price,
            @RequestParam String propertyFor,
            @RequestParam Integer bedrooms,
            @RequestParam Integer bathrooms,
            @RequestParam Integer balconies,
            @RequestParam java.math.BigDecimal areaSqft,
            @RequestParam(required = false) String furnishingStatus,
            @RequestParam Long locationId,
            @RequestParam Long categoryId,
            @RequestParam(defaultValue = "false") boolean featured,
            RedirectAttributes redirectAttributes) {

        try {

            propertyService.updateProperty(
                    id, title, description, price,
                    propertyFor, bedrooms, bathrooms,
                    balconies, areaSqft, furnishingStatus,
                    locationId, categoryId, featured);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Property updated successfully!");

            return "redirect:/admin/properties";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());

            return "redirect:/admin/properties/edit/" + id;
        }
    }
    

    // Delete property
    @PostMapping("/delete")
    public String deleteProperty(
            @RequestParam Long id,
            RedirectAttributes redirectAttributes) {

        try {
            propertyService.deleteProperty(id);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Property and its images deleted successfully!");

        } catch (IllegalArgumentException | IllegalStateException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Unable to delete property: " + e.getMessage());
        }

        return "redirect:/admin/properties";
    }

}
