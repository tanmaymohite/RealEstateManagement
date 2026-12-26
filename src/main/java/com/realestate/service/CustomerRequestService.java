
package com.realestate.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.realestate.entity.Property;
import com.realestate.whatsapp.WhatsAppService;

@Service
public class CustomerRequestService {

    private final EnquiryService enquiryService;
    private final SiteVisitService siteVisitService;
    private final PropertyService propertyService;
    private final WhatsAppService whatsAppService;

    @Value("${whatsapp.admin-number}")
    private String adminNumber;

    @Value("${whatsapp.notifications.enabled:false}")
    private boolean notificationsEnabled;

    public CustomerRequestService(
            EnquiryService enquiryService,
            SiteVisitService siteVisitService,
            PropertyService propertyService,
            WhatsAppService whatsAppService) {

        this.enquiryService = enquiryService;
        this.siteVisitService = siteVisitService;
        this.propertyService = propertyService;
        this.whatsAppService = whatsAppService;
    }

    // Convert 10-digit Indian mobile number to WhatsApp format.
    private String formatWhatsAppNumber(String phone) {

        if (phone == null) {
            return null;
        }

        String digits = phone.replaceAll("\\D", "");

        if (digits.length() != 10) {
            return null;
        }

        return "91" + digits;
    }

    @Transactional
    public void submitRequest(
            Long propertyId,
            String customerName,
            String phone,
            String email,
            String message,
            LocalDateTime visitDateTime) {

        // Always create the enquiry.
        enquiryService.createEnquiry(
                propertyId,
                customerName,
                phone,
                email,
                message
        );

        // Create site visit only when date and time are selected.
        if (visitDateTime != null) {
            siteVisitService.createSiteVisit(
                    propertyId,
                    customerName,
                    phone,
                    email,
                    visitDateTime
            );
        }

        // Capture property details.
        Property property = propertyService.getPropertyById(propertyId);

        String propertyName = property.getTitle()
                + " (" + property.getPropertyCode() + ")";

        String customerWhatsAppNumber = formatWhatsAppNumber(phone);

        String formattedVisitDateTime = visitDateTime == null
                ? null
                : visitDateTime.format(
                        DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")
                );

        // Send notifications only after successful database commit.
        if (notificationsEnabled
                && TransactionSynchronizationManager.isSynchronizationActive()) {

            TransactionSynchronizationManager.registerSynchronization(
                    new TransactionSynchronization() {

                        @Override
                        public void afterCommit() {

                            // 1. Admin: Property enquiry alert.
                            try {
                                whatsAppService.sendTemplateMessage(
                                        adminNumber,
                                        customerName,
                                        phone,
                                        propertyName
                                );

                                System.out.println(
                                        "Admin enquiry WhatsApp notification sent."
                                );

                            } catch (Exception e) {
                                System.err.println(
                                        "Admin enquiry WhatsApp failed: "
                                                + e.getMessage()
                                );
                            }

                            // 2. Customer: Enquiry confirmation.
                            if (customerWhatsAppNumber != null) {
                                try {
                                    whatsAppService.sendCustomerEnquiryConfirmation(
                                            customerWhatsAppNumber,
                                            customerName,
                                            propertyName
                                    );

                                    System.out.println(
                                            "Customer enquiry confirmation sent."
                                    );

                                } catch (Exception e) {
                                    System.err.println(
                                            "Customer enquiry WhatsApp failed: "
                                                    + e.getMessage()
                                    );
                                }
                            } else {
                                System.err.println(
                                        "Customer WhatsApp skipped: Invalid 10-digit mobile number."
                                );
                            }

                            // 3. Admin: Site visit alert.
                            if (visitDateTime != null) {
                                try {
                                    whatsAppService.sendSiteVisitTemplateMessage(
                                            adminNumber,
                                            customerName,
                                            phone,
                                            propertyName,
                                            formattedVisitDateTime
                                    );

                                    System.out.println(
                                            "Admin site visit WhatsApp notification sent."
                                    );

                                } catch (Exception e) {
                                    System.err.println(
                                            "Admin site visit WhatsApp failed: "
                                                    + e.getMessage()
                                    );
                                }

                                // 4. Customer: Site visit confirmation.
                                if (customerWhatsAppNumber != null) {
                                    try {
                                        whatsAppService.sendCustomerSiteVisitConfirmation(
                                                customerWhatsAppNumber,
                                                customerName,
                                                propertyName,
                                                formattedVisitDateTime
                                        );

                                        System.out.println(
                                                "Customer site visit confirmation sent."
                                        );

                                    } catch (Exception e) {
                                        System.err.println(
                                                "Customer site visit WhatsApp failed: "
                                                        + e.getMessage()
                                        );
                                    }
                                }
                            }
                        }
                    }
            );
        }
    }
}
