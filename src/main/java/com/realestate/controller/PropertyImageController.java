
package com.realestate.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.realestate.service.PropertyImageService;
import com.realestate.service.PropertyService;

@Controller
@RequestMapping("/admin/properties/{propertyId}/images")
public class PropertyImageController {

    private final PropertyImageService imageService;
    private final PropertyService propertyService;

    public PropertyImageController(
            PropertyImageService imageService,
            PropertyService propertyService) {

        this.imageService = imageService;
        this.propertyService = propertyService;
    }

    // Open image management page
    @GetMapping
    public String manageImages(
            @PathVariable Long propertyId,
            Model model) {

        model.addAttribute(
                "property",
                propertyService.getPropertyById(propertyId));

        model.addAttribute(
                "images",
                imageService.getImagesByProperty(propertyId));

        return "admin/property-images";
    }

    // Upload multiple images
    @PostMapping("/upload")
    public String uploadImages(
            @PathVariable Long propertyId,
            @RequestParam("image") List<MultipartFile> images,
            RedirectAttributes redirectAttributes) {

        int uploadedCount = 0;

        try {
            for (MultipartFile image : images) {

                if (image != null && !image.isEmpty()) {
                    imageService.uploadImage(propertyId, image);
                    uploadedCount++;
                }
            }

            if (uploadedCount == 0) {
                throw new IllegalArgumentException(
                        "Please select at least one image.");
            }

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    uploadedCount + " image(s) uploaded successfully!");

        } catch (IllegalArgumentException | IllegalStateException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage());
        }

        return "redirect:/admin/properties/" + propertyId + "/images";
    }

    // Set primary image
    @PostMapping("/primary")
    public String setPrimaryImage(
            @PathVariable Long propertyId,
            @RequestParam Long imageId,
            RedirectAttributes redirectAttributes) {

        try {
            imageService.setPrimaryImage(imageId);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Primary image updated successfully!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage());
        }

        return "redirect:/admin/properties/" + propertyId + "/images";
    }

    // Delete image
    @PostMapping("/delete")
    public String deleteImage(
            @PathVariable Long propertyId,
            @RequestParam Long imageId,
            RedirectAttributes redirectAttributes) {

        try {
            imageService.deleteImage(imageId);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Image deleted successfully!");

        } catch (IllegalArgumentException | IllegalStateException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage());
        }

        return "redirect:/admin/properties/" + propertyId + "/images";
    }
}
