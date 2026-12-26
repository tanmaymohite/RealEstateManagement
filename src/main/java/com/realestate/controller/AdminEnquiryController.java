
package com.realestate.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.realestate.service.EnquiryService;

@Controller
public class AdminEnquiryController {

    private final EnquiryService enquiryService;

    public AdminEnquiryController(EnquiryService enquiryService) {
        this.enquiryService = enquiryService;
    }

    @GetMapping("/admin/enquiries")
    public String viewEnquiries(Model model) {

        model.addAttribute(
            "enquiries",
            enquiryService.getAllEnquiries()
        );

        return "admin/enquiries";
    }

    @PostMapping("/admin/enquiries/update-status")
    public String updateEnquiryStatus(
            @RequestParam Long id,
            @RequestParam String status,
            RedirectAttributes redirectAttributes) {

        try {
            enquiryService.updateEnquiryStatus(id, status);

            redirectAttributes.addFlashAttribute(
                "successMessage",
                "Enquiry status updated successfully!"
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                "errorMessage",
                e.getMessage()
            );
        }

        return "redirect:/admin/enquiries";
    }
}
