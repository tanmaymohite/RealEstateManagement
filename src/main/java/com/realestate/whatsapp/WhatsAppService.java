
package com.realestate.whatsapp;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class WhatsAppService {

    @Value("${whatsapp.api.url}")
    private String apiUrl;

    @Value("${whatsapp.api.version}")
    private String apiVersion;

    @Value("${whatsapp.phone-number-id}")
    private String phoneNumberId;

    @Value("${whatsapp.access-token}")
    private String accessToken;

    private final RestClient restClient = RestClient.create();

    private String sendTemplate(
            String recipientNumber,
            String templateName,
            String languageCode,
            List<String> values) {

        String endpoint = apiUrl + "/" + apiVersion + "/"
                + phoneNumberId + "/messages";

        List<Map<String, Object>> parameters = values.stream()
                .map(value -> Map.<String, Object>of(
                        "type", "text",
                        "text", value))
                .toList();

        Map<String, Object> bodyComponent = Map.of(
                "type", "body",
                "parameters", parameters
        );

        Map<String, Object> template = Map.of(
                "name", templateName,
                "language", Map.of("code", languageCode),
                "components", List.of(bodyComponent)
        );

        Map<String, Object> payload = Map.of(
                "messaging_product", "whatsapp",
                "recipient_type", "individual",
                "to", recipientNumber,
                "type", "template",
                "template", template
        );

        return restClient.post()
                .uri(endpoint)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .body(payload)
                .retrieve()
                .body(String.class);
    }

    // Test message
    public String sendTestMessage(String recipientNumber) {

        return sendTemplate(
                recipientNumber,
                "hello_world",
                "en_US",
                List.of()
        );
    }

    // Admin: Property enquiry alert
    public String sendTemplateMessage(
            String recipientNumber,
            String customerName,
            String customerPhone,
            String propertyName) {

        return sendTemplate(
                recipientNumber,
                "property_enquiry_alert",
                "en_US",
                List.of(customerName, customerPhone, propertyName)
        );
    }

    // Admin: Site visit alert
    public String sendSiteVisitTemplateMessage(
            String recipientNumber,
            String customerName,
            String customerPhone,
            String propertyName,
            String visitDateTime) {

        return sendTemplate(
                recipientNumber,
                "site_visit_alert",
                "en",
                List.of(
                        customerName,
                        customerPhone,
                        propertyName,
                        visitDateTime
                )
        );
    }

    // Customer: Enquiry confirmation
    public String sendCustomerEnquiryConfirmation(
            String recipientNumber,
            String customerName,
            String propertyName) {

        return sendTemplate(
                recipientNumber,
                "customer_enquiry_confirmation",
                "en_US",
                List.of(customerName, propertyName)
        );
    }

    // Customer: Site visit confirmation
    public String sendCustomerSiteVisitConfirmation(
            String recipientNumber,
            String customerName,
            String propertyName,
            String visitDateTime) {

        return sendTemplate(
                recipientNumber,
                "customer_site_visit_confirmation",
                "en_US",
                List.of(customerName, propertyName, visitDateTime)
        );
    }
}
