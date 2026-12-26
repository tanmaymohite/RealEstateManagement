
package com.realestate.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.realestate.whatsapp.WhatsAppService;

@Controller
@RequestMapping("/admin/whatsapp")
public class AdminWhatsAppController {

    private final WhatsAppService whatsAppService;

    public AdminWhatsAppController(WhatsAppService whatsAppService) {
        this.whatsAppService = whatsAppService;
    }

    @GetMapping("/test")
    public String testPage() {
        return "admin/whatsapp-test";
    }

    @PostMapping("/send-test")
    public String sendTestMessage(
            @RequestParam String recipientNumber,
            RedirectAttributes redirectAttributes) {

        try {
            String response = whatsAppService.sendTestMessage(recipientNumber);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "WhatsApp test message sent successfully!");

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Failed to send WhatsApp message: " + e.getMessage());
        }

        return "redirect:/admin/whatsapp/test";
    }
}
