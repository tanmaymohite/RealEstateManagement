
package com.realestate.controller;

import java.io.IOException;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.realestate.service.PropertyService;
import com.realestate.service.EnquiryService;
import com.realestate.service.SiteVisitService;
import com.realestate.service.ReportPdfService;

@Controller
@RequestMapping("/admin/reports")
public class AdminReportsController {

    private final PropertyService propertyService;
    private final EnquiryService enquiryService;
    private final SiteVisitService siteVisitService;
    private final ReportPdfService reportPdfService;

    public AdminReportsController(
            PropertyService propertyService,
            EnquiryService enquiryService,
            SiteVisitService siteVisitService,
            ReportPdfService reportPdfService) {

        this.propertyService = propertyService;
        this.enquiryService = enquiryService;
        this.siteVisitService = siteVisitService;
        this.reportPdfService = reportPdfService;
    }

    @GetMapping
    public String reports(Model model) {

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

        return "admin/reports";
    }

    // Download PDF Report
    @GetMapping("/pdf")
    public ResponseEntity<byte[]> downloadPdf() throws IOException {

        byte[] pdf = reportPdfService.generateReport();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=RealEstate_Report.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .contentLength(pdf.length)
                .body(pdf);
    }
}
