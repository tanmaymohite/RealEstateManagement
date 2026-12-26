
package com.realestate.controller;

import java.time.LocalDateTime;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.realestate.service.SiteVisitService;

@Controller
public class SiteVisitController {

    private final SiteVisitService siteVisitService;

    public SiteVisitController(SiteVisitService siteVisitService) {
        this.siteVisitService = siteVisitService;
    }

    // Customer submits a site visit request
    @PostMapping("/property/{id}/book-visit")
    public String bookSiteVisit(
            @PathVariable Long id,
            @RequestParam String customerName,
            @RequestParam String phone,
            @RequestParam(required = false) String email,
            @RequestParam LocalDateTime visitDateTime,
            RedirectAttributes redirectAttributes) {

        try {

            siteVisitService.createSiteVisit(
                id,
                customerName,
                phone,
                email,
                visitDateTime
            );

            redirectAttributes.addFlashAttribute(
                "successMessage",
                "Your site visit request has been submitted successfully! Our team will contact you for confirmation."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                "errorMessage",
                e.getMessage()
            );

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                "errorMessage",
                "Unable to submit your site visit request. Please try again."
            );
        }

        return "redirect:/property/" + id + "#site-visit";
    }
}
