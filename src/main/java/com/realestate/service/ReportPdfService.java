
package com.realestate.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import org.springframework.stereotype.Service;

@Service
public class ReportPdfService {

    private final PropertyService propertyService;
    private final EnquiryService enquiryService;
    private final SiteVisitService siteVisitService;

    public ReportPdfService(
            PropertyService propertyService,
            EnquiryService enquiryService,
            SiteVisitService siteVisitService) {

        this.propertyService = propertyService;
        this.enquiryService = enquiryService;
        this.siteVisitService = siteVisitService;
    }

    public byte[] generateReport() throws IOException {

        try (PDDocument document = new PDDocument();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            PDPage page = new PDPage();
            document.addPage(page);

            PDType1Font regularFont =
                    new PDType1Font(Standard14Fonts.FontName.HELVETICA);

            PDType1Font boldFont =
                    new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);

            try (PDPageContentStream contentStream =
                         new PDPageContentStream(document, page)) {

                contentStream.beginText();

                contentStream.setFont(boldFont, 20);
                contentStream.newLineAtOffset(50, 750);
                contentStream.showText("REAL ESTATE MANAGEMENT");
                contentStream.setLeading(25);
                contentStream.newLine();

                contentStream.setFont(boldFont, 15);
                contentStream.showText("Business Analytics Report");
                contentStream.newLine();

                contentStream.setFont(regularFont, 10);
                contentStream.showText(
                        "Generated: " +
                        LocalDateTime.now().format(
                                DateTimeFormatter.ofPattern(
                                        "dd-MM-yyyy HH:mm"
                                )
                        )
                );

                contentStream.newLine();
                contentStream.newLine();

                // Property Statistics
                contentStream.setFont(boldFont, 13);
                contentStream.showText("1. PROPERTY INVENTORY");
                contentStream.newLine();

                contentStream.setFont(regularFont, 11);

                writeLine(contentStream,
                        "Total Properties: " +
                        propertyService.countAllProperties());

                writeLine(contentStream,
                        "Available Properties: " +
                        propertyService.countPropertiesByStatus("AVAILABLE"));

                writeLine(contentStream,
                        "Sold Properties: " +
                        propertyService.countPropertiesByStatus("SOLD"));

                writeLine(contentStream,
                        "Rented Properties: " +
                        propertyService.countPropertiesByStatus("RENTED"));

                contentStream.newLine();

                // Enquiry Statistics
                contentStream.setFont(boldFont, 13);
                contentStream.showText("2. CUSTOMER ENQUIRIES");
                contentStream.newLine();

                contentStream.setFont(regularFont, 11);

                writeLine(contentStream,
                        "Total Enquiries: " +
                        enquiryService.countAllEnquiries());

                writeLine(contentStream,
                        "New Enquiries: " +
                        enquiryService.countEnquiriesByStatus("NEW"));

                writeLine(contentStream,
                        "Contacted Enquiries: " +
                        enquiryService.countEnquiriesByStatus("CONTACTED"));

                writeLine(contentStream,
                        "Closed Enquiries: " +
                        enquiryService.countEnquiriesByStatus("CLOSED"));

                contentStream.newLine();

                // Site Visit Statistics
                contentStream.setFont(boldFont, 13);
                contentStream.showText("3. SITE VISITS");
                contentStream.newLine();

                contentStream.setFont(regularFont, 11);

                writeLine(contentStream,
                        "Total Site Visits: " +
                        siteVisitService.countAllSiteVisits());

                writeLine(contentStream,
                        "Pending Visits: " +
                        siteVisitService.countSiteVisitsByStatus("PENDING"));

                writeLine(contentStream,
                        "Approved Visits: " +
                        siteVisitService.countSiteVisitsByStatus("APPROVED"));

                writeLine(contentStream,
                        "Rejected Visits: " +
                        siteVisitService.countSiteVisitsByStatus("REJECTED"));

                writeLine(contentStream,
                        "Completed Visits: " +
                        siteVisitService.countSiteVisitsByStatus("COMPLETED"));

                contentStream.endText();
            }

            document.save(outputStream);

            return outputStream.toByteArray();
        }
    }

    private void writeLine(
            PDPageContentStream contentStream,
            String text) throws IOException {

        contentStream.showText(text);
        contentStream.newLine();
    }
}
