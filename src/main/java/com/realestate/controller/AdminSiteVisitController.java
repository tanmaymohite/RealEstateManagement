
package com.realestate.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.realestate.service.SiteVisitService;

@Controller
public class AdminSiteVisitController {

    private final SiteVisitService siteVisitService;

    public AdminSiteVisitController(SiteVisitService siteVisitService) {
        this.siteVisitService = siteVisitService;
    }

    // Display all site visit requests
    @GetMapping("/admin/site-visits")
    public String viewSiteVisits(Model model) {

        model.addAttribute(
            "siteVisits",
            siteVisitService.getAllSiteVisits()
        );

        return "admin/site-visits";
    }

    // Update site visit status
    @PostMapping("/admin/site-visits/update-status")
    public String updateSiteVisitStatus(
            @RequestParam Long id,
            @RequestParam String status,
            RedirectAttributes redirectAttributes) {

        try {

            siteVisitService.updateSiteVisitStatus(id, status);

            redirectAttributes.addFlashAttribute(
                "successMessage",
                "Site visit status updated successfully!"
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                "errorMessage",
                e.getMessage()
            );
        }

        return "redirect:/admin/site-visits";
    }
}
