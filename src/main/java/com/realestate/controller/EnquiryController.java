
package com.realestate.controller;

import java.time.LocalDateTime;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.realestate.service.CustomerRequestService;

@Controller
public class EnquiryController {

    private final CustomerRequestService customerRequestService;

    public EnquiryController(CustomerRequestService customerRequestService) {
        this.customerRequestService = customerRequestService;
    }

    @PostMapping("/property/{id}/enquiry")
    public String submitEnquiry(
            @PathVariable Long id,

            @RequestParam String customerName,
            @RequestParam String phone,
            @RequestParam(required = false) String email,
            @RequestParam String message,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime visitDateTime,

            RedirectAttributes redirectAttributes) {

        try {

            customerRequestService.submitRequest(
                    id,
                    customerName,
                    phone,
                    email,
                    message,
                    visitDateTime
            );

            if (visitDateTime != null) {
                redirectAttributes.addFlashAttribute(
                        "successMessage",
                        "Your enquiry and site visit request have been submitted successfully! Our team will contact you to confirm the visit."
                );
            } else {
                redirectAttributes.addFlashAttribute(
                        "successMessage",
                        "Your enquiry has been submitted successfully! Our team will contact you soon."
                );
            }

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage()
            );

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Unable to submit your request. Please try again."
            );
        }

        return "redirect:/property/" + id + "#enquiry";
    }
}
