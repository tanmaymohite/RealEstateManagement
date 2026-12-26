
package com.realestate.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.realestate.service.LocationService;

@Controller
@RequestMapping("/admin/locations")
public class LocationController {

    private final LocationService locationService;

    public LocationController(LocationService locationService) {
        this.locationService = locationService;
    }

    @GetMapping
    public String locations(Model model) {

        model.addAttribute(
                "locations",
                locationService.getAllLocations());

        model.addAttribute(
                "cities",
                locationService.getActiveCities());

        return "admin/locations";
    }

    @PostMapping("/add")
    public String addLocation(
            @RequestParam String name,
            @RequestParam(required = false) Long parentId,
            RedirectAttributes redirectAttributes) {

        try {
            locationService.createLocation(name, parentId);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Location added successfully!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage());
        }

        return "redirect:/admin/locations";
    }

    @PostMapping("/update")
    public String updateLocation(
            @RequestParam Long id,
            @RequestParam String name,
            RedirectAttributes redirectAttributes) {

        try {
            locationService.updateLocation(id, name);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Location updated successfully!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage());
        }

        return "redirect:/admin/locations";
    }

    @PostMapping("/deactivate")
    public String deactivateLocation(
            @RequestParam Long id,
            RedirectAttributes redirectAttributes) {

        try {
            locationService.deactivateLocation(id);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Location deactivated successfully!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage());
        }

        return "redirect:/admin/locations";
    }

    // Permanently delete an unused location
    @PostMapping("/delete")
    public String deleteLocation(
            @RequestParam Long id,
            RedirectAttributes redirectAttributes) {

        try {
            locationService.deleteLocation(id);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Location permanently deleted successfully!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage());
        }

        return "redirect:/admin/locations";
    }
}
