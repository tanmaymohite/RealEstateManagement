
package com.realestate.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.realestate.service.PropertyService;
import com.realestate.service.EnquiryService;
import com.realestate.service.SiteVisitService;

@Controller
public class AdminDashboardController {

    private final PropertyService propertyService;
    private final EnquiryService enquiryService;
    private final SiteVisitService siteVisitService;

    public AdminDashboardController(
            PropertyService propertyService,
            EnquiryService enquiryService,
            SiteVisitService siteVisitService) {

        this.propertyService = propertyService;
        this.enquiryService = enquiryService;
        this.siteVisitService = siteVisitService;
    }

    @GetMapping("/admin/dashboard")
    public String dashboard(Model model) {

        // Property Statistics
        model.addAttribute("totalProperties",
                propertyService.countAllProperties());

        model.addAttribute("availableProperties",
                propertyService.countPropertiesByStatus("AVAILABLE"));

        model.addAttribute("soldProperties",
                propertyService.countPropertiesByStatus("SOLD"));

        model.addAttribute("rentedProperties",
                propertyService.countPropertiesByStatus("RENTED"));

        // Enquiry Statistics
        model.addAttribute("totalEnquiries",
                enquiryService.countAllEnquiries());

        model.addAttribute("newEnquiries",
                enquiryService.countEnquiriesByStatus("NEW"));

        model.addAttribute("contactedEnquiries",
                enquiryService.countEnquiriesByStatus("CONTACTED"));

        model.addAttribute("closedEnquiries",
                enquiryService.countEnquiriesByStatus("CLOSED"));

        // Site Visit Statistics
        model.addAttribute("totalSiteVisits",
                siteVisitService.countAllSiteVisits());

        model.addAttribute("pendingSiteVisits",
                siteVisitService.countSiteVisitsByStatus("PENDING"));

        model.addAttribute("approvedSiteVisits",
                siteVisitService.countSiteVisitsByStatus("APPROVED"));

        model.addAttribute("rejectedSiteVisits",
                siteVisitService.countSiteVisitsByStatus("REJECTED"));

        model.addAttribute("completedSiteVisits",
                siteVisitService.countSiteVisitsByStatus("COMPLETED"));

        return "admin/dashboard";
    }
}
