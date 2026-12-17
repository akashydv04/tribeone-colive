package com.keshavnest.keshavnest.service;

import com.itextpdf.html2pdf.HtmlConverter;
import com.keshavnest.keshavnest.model.invoice.Invoice;
import com.keshavnest.keshavnest.controller.rent.Rent;
import com.keshavnest.keshavnest.model.tenant.response.TenantDetails;
import com.keshavnest.keshavnest.repository.InvoiceRepository;
import com.keshavnest.keshavnest.service.room.RoomService;
import com.keshavnest.keshavnest.model.room.Room;
import com.keshavnest.keshavnest.service.FileStorageService;
import com.keshavnest.keshavnest.service.EmailService;
import com.keshavnest.keshavnest.model.property.PropertyDetailsDTO;
import jakarta.mail.Message;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class InvoiceService {

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private RoomService roomService;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private EmailService emailService;

    @Value("${app.invoice.storage.path:/tmp/invoices}")
    private String invoiceStoragePath;

    public Invoice createInvoice(Rent rent, TenantDetails tenant) {
        Invoice invoice = new Invoice();
        invoice.setInvoiceNumber(generateInvoiceNumber());
        invoice.setTenant(tenant);
        invoice.setRent(rent);
        invoice.setAmount(rent.getAmount());
        invoice.setTaxAmount(calculateTax(rent.getAmount()));
        invoice.setTotalAmount(rent.getAmount() + invoice.getTaxAmount());
        invoice.setInvoiceDate(LocalDateTime.now());
        // Convert string dueDate to LocalDateTime
        LocalDateTime dueDateTime;
        try {
            // Assuming dueDate is in format "yyyy-MM-dd" or similar
            dueDateTime = LocalDateTime.parse(rent.getDueDate() + "T00:00:00");
        } catch (Exception e) {
            dueDateTime = LocalDateTime.now().plusDays(30); // Default to 30 days from now
        }
        invoice.setDueDate(dueDateTime);
        invoice.setPaymentDate(LocalDateTime.now());
        invoice.setStatus("PAID");
        
        // Get property and room details
        String propertyName = "Unknown Property";
        String roomNumber = "Unknown Room";
        if (tenant.getRoomId() != null) {
            try {
                Long roomId = Long.parseLong(tenant.getRoomId());
                var roomOpt = roomService.findRoomById(roomId);
                if (roomOpt.isPresent()) {
                    Room room = roomOpt.get();
                    propertyName = room.getProperty().getPropertyName();
                    roomNumber = room.getRoomNumber();
                }
            } catch (Exception e) {
                // Use defaults if room lookup fails
            }
        }
        
        invoice.setPropertyName(propertyName);
        invoice.setRoomNumber(roomNumber);
        invoice.setNotes("Rent payment invoice for " + propertyName + " - Room " + roomNumber);
        invoice.setCreatedDate(LocalDateTime.now());
        invoice.setUpdatedDate(LocalDateTime.now());

        return invoiceRepository.save(invoice);
    }

    public String generatePDFInvoice(Invoice invoice) throws IOException {
        String htmlContent = generateInvoiceHTML(invoice);
        String fileName = "invoice_" + invoice.getInvoiceNumber() + "_" + UUID.randomUUID().toString() + ".pdf";

        // Generate PDF from HTML
        byte[] pdfData;
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            HtmlConverter.convertToPdf(htmlContent, baos);
            pdfData = baos.toByteArray();
        }

        // Save PDF using FileStorageService and get unique URL
        try {
            String fileUrl = fileStorageService.storeInvoiceFile(pdfData, fileName);
            String actualFileName = fileStorageService.extractFileNameFromUrl(fileUrl);
            invoice.setPdfFilePath("invoices/" + actualFileName);
            invoice.setPdfUrl(fileUrl);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save PDF file", e);
        }

        invoiceRepository.save(invoice);
        return invoice.getPdfFilePath();
    }

    private void sendInvoiceEmail(Invoice invoice, TenantDetails tenant, Rent rent, PropertyDetailsDTO property) {
        try {
            // Generate PDF
            String htmlContent = generateInvoiceHTML(invoice);
            byte[] pdfBytes = generatePDF(htmlContent);
            String fileName = "invoice_" + invoice.getInvoiceNumber() + ".pdf";

            // Send email to tenant
            emailService.sendInvoiceToTenant(
                tenant.getEmail(),
                tenant.getTenantName(),
                invoice.getInvoiceNumber(),
                invoice.getPropertyName(),
                invoice.getRoomNumber(),
                invoice.getTotalAmount(),
                pdfBytes,
                fileName
            );

            // Send email to property owner
            if (property != null && property.getPropertyOwnerEmail() != null) {
                emailService.sendInvoiceToOwner(
                    property.getPropertyOwnerEmail(),
                    property.getPropertyOwnerEmail(), // Using email as name for now
                    tenant.getTenantName(),
                    invoice.getInvoiceNumber(),
                    property.getPropertyName(),
                    invoice.getRoomNumber(),
                    invoice.getTotalAmount(),
                    pdfBytes,
                    fileName
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
            // Log error but don't fail the invoice creation
        }
    }

    public void sendInvoiceEmail(Invoice invoice, String tenantEmail, String ownerEmail) {
        try {
            String subject = "🧾 Rent Payment Invoice - " + invoice.getPropertyName() + " Room " + invoice.getRoomNumber();
            String htmlContent = generateInvoiceEmailHTML(invoice);

            // Send to tenant
            sendEmailWithAttachment(tenantEmail, subject, htmlContent, invoice.getPdfFilePath());

            // Send to owner if email is provided
            if (ownerEmail != null && !ownerEmail.isEmpty()) {
                sendEmailWithAttachment(ownerEmail, subject, htmlContent, invoice.getPdfFilePath());
            }

        } catch (Exception e) {
            System.err.println("Error sending invoice email: " + e.getMessage());
            throw new RuntimeException("Failed to send invoice email", e);
        }
    }

    public void sendInvoiceEmailWithAttachmentAndLink(Invoice invoice, String tenantEmail, String ownerEmail) {
        try {
            String subject = "🧾 Rent Payment Invoice - " + invoice.getPropertyName() + " Room " + invoice.getRoomNumber();
            
            // Generate PDF bytes for attachment
            String htmlContent = generateInvoiceHTML(invoice);
            byte[] pdfBytes = generatePDF(htmlContent);
            String fileName = "invoice_" + invoice.getInvoiceNumber() + ".pdf";
            
            // Generate email HTML content with download link
            String emailHtmlContent = generateInvoiceEmailHTML(invoice);

            // Send to tenant with both attachment and download link
            emailService.sendInvoiceToTenant(
                tenantEmail,
                invoice.getTenant().getTenantName(),
                invoice.getInvoiceNumber(),
                invoice.getPropertyName(),
                invoice.getRoomNumber(),
                invoice.getTotalAmount(),
                pdfBytes,
                fileName
            );

            // Send to owner if email is provided
            if (ownerEmail != null && !ownerEmail.isEmpty()) {
                emailService.sendInvoiceToOwner(
                    ownerEmail,
                    "Property Owner", // Default owner name
                    invoice.getTenant().getTenantName(),
                    invoice.getInvoiceNumber(),
                    invoice.getPropertyName(),
                    invoice.getRoomNumber(),
                    invoice.getTotalAmount(),
                    pdfBytes,
                    fileName
                );
            }

        } catch (Exception e) {
            System.err.println("Error sending invoice email with attachment and link: " + e.getMessage());
            throw new RuntimeException("Failed to send invoice email with attachment and link", e);
        }
    }

    public String sendTestInvoiceEmail(String tenantEmail, String ownerEmail) {
        try {
            // Create a sample invoice for testing (without saving to database)
            String invoiceNumber = "TEST-" + System.currentTimeMillis();
            String propertyName = "Sample Property";
            String roomNumber = "101";
            double amount = 21186.44; // Base amount before tax
            double taxAmount = 3813.56; // 18% GST
            double totalAmount = 25000.0;
            String tenantName = "Test Tenant";
            String mobileNumber = "+91-9876543210";
            
            // Create mock invoice HTML content
            String htmlContent = generateTestInvoiceHTML(invoiceNumber, propertyName, roomNumber, 
                amount, taxAmount, totalAmount, tenantName, mobileNumber, tenantEmail);
            
            // Generate PDF bytes for attachment
            byte[] pdfBytes = generatePDF(htmlContent);
            String fileName = "test_invoice_" + invoiceNumber + ".pdf";
            
            // Send email to tenant
            emailService.sendInvoiceToTenant(
                tenantEmail,
                tenantName,
                invoiceNumber,
                propertyName,
                roomNumber,
                totalAmount,
                pdfBytes,
                fileName
            );
            
            // Send to owner if provided
            if (ownerEmail != null && !ownerEmail.isEmpty()) {
                emailService.sendInvoiceToOwner(
                    ownerEmail,
                    "Property Owner",
                    tenantName,
                    invoiceNumber,
                    propertyName,
                    roomNumber,
                    totalAmount,
                    pdfBytes,
                    fileName
                );
            }
            
            String mockDownloadUrl = "http://localhost:8005/api/files/invoices/" + fileName + "/download";
            return "Test invoice email sent successfully with PDF attachment and download link to: " + tenantEmail + 
                (ownerEmail != null ? " and " + ownerEmail : "") + 
                ". Mock download link: " + mockDownloadUrl;
                
        } catch (Exception e) {
            throw new RuntimeException("Failed to send test invoice email: " + e.getMessage(), e);
        }
    }

    private String generateTestInvoiceHTML(String invoiceNumber, String propertyName, String roomNumber,
                                          double amount, double taxAmount, double totalAmount,
                                          String tenantName, String mobileNumber, String tenantEmail) {
        return "<!DOCTYPE html>\n" +
                "<html lang='en'>\n" +
                "<head>\n" +
                "    <meta charset='UTF-8'>\n" +
                "    <meta name='viewport' content='width=device-width, initial-scale=1.0'>\n" +
                "    <title>Payment Receipt - " + invoiceNumber + "</title>\n" +
                "    <style>\n" +
                "        @import url('https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700;800&display=swap');\n" +
                "        * { margin: 0; padding: 0; box-sizing: border-box; }\n" +
                "        body { \n" +
                "            font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; \n" +
                "            line-height: 1.3; \n" +
                "            color: #1a202c; \n" +
                "            background: #f7fafc; \n" +
                "            padding: 5px; \n" +
                "            font-size: 10px; \n" +
                "            -webkit-font-smoothing: antialiased; \n" +
                "            -moz-osx-font-smoothing: grayscale; \n" +
                "        }\n" +
                "        .receipt-container { \n" +
                "            max-width: 800px; \n" +
                "            margin: 0 auto; \n" +
                "            background: #ffffff; \n" +
                "            border: none; \n" +
                "            border-radius: 8px; \n" +
                "            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05); \n" +
                "            overflow: hidden; \n" +
                "        }\n" +
                "        .header { \n" +
                "            padding: 15px 20px 10px; \n" +
                "            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); \n" +
                "            color: white; \n" +
                "            position: relative; \n" +
                "        }\n" +
                "        .header-top { \n" +
                "            display: flex; \n" +
                "            justify-content: space-between; \n" +
                "            align-items: flex-start; \n" +
                "            margin-bottom: 8px; \n" +
                "            position: relative; \n" +
                "            z-index: 1; \n" +
                "        }\n" +
                "        .company-logo { \n" +
                "            display: flex; \n" +
                "            align-items: center; \n" +
                "            gap: 12px; \n" +
                "        }\n" +
                "        .logo-icon { \n" +
                "            width: 40px; \n" +
                "            height: 40px; \n" +
                "            background: rgba(255, 255, 255, 0.2); \n" +
                "            border: 2px solid rgba(255, 255, 255, 0.3); \n" +
                "            border-radius: 8px; \n" +
                "            display: flex; \n" +
                "            align-items: center; \n" +
                "            justify-content: center; \n" +
                "            color: white; \n" +
                "            font-weight: 800; \n" +
                "            font-size: 16px; \n" +
                "        }\n" +
                "        .company-name { \n" +
                "            font-size: 20px; \n" +
                "            font-weight: 800; \n" +
                "            color: white; \n" +
                "            letter-spacing: -0.5px; \n" +
                "        }\n" +
                "        .company-details { \n" +
                "            text-align: right; \n" +
                "            font-size: 10px; \n" +
                "            color: rgba(255, 255, 255, 0.9); \n" +
                "            line-height: 1.3; \n" +
                "            background: rgba(255, 255, 255, 0.1); \n" +
                "            padding: 10px; \n" +
                "            border-radius: 6px; \n" +
                "        }\n" +
                "        .receipt-title { \n" +
                "            text-align: center; \n" +
                "            margin: 10px 0 0; \n" +
                "            position: relative; \n" +
                "            z-index: 1; \n" +
                "        }\n" +
                "        .receipt-title h1 { \n" +
                "            font-size: 22px; \n" +
                "            font-weight: 700; \n" +
                "            color: white; \n" +
                "            letter-spacing: 2px; \n" +
                "            margin: 0; \n" +
                "        }\n" +
                "        .content { \n" +
                "            padding: 15px 20px; \n" +
                "        }\n" +
                "        .receipt-info { \n" +
                "            display: grid; \n" +
                "            grid-template-columns: 1fr 1fr; \n" +
                "            gap: 10px; \n" +
                "            margin-bottom: 10px; \n" +
                "        }\n" +
                "        .info-box { \n" +
                "            background: #f8fafc; \n" +
                "            padding: 10px; \n" +
                "            border-radius: 4px; \n" +
                "            border: 1px solid #e2e8f0; \n" +
                "        }\n" +
                "        .info-box h3 { \n" +
                "            font-size: 10px; \n" +
                "            font-weight: 700; \n" +
                "            color: #2d3748; \n" +
                "            margin-bottom: 10px; \n" +
                "            text-transform: uppercase; \n" +
                "            letter-spacing: 0.5px; \n" +
                "            padding-bottom: 4px; \n" +
                "            border-bottom: 2px solid #667eea; \n" +
                "        }\n" +
                "        .info-item { \n" +
                "            display: flex; \n" +
                "            justify-content: space-between; \n" +
                "            align-items: center; \n" +
                "            margin-bottom: 6px; \n" +
                "            padding: 2px 0; \n" +
                "            border-bottom: 1px solid #f1f5f9; \n" +
                "        }\n" +
                "        .info-item:last-child { \n" +
                "            border-bottom: none; \n" +
                "            margin-bottom: 0; \n" +
                "        }\n" +
                "        .info-label { \n" +
                "            font-weight: 500; \n" +
                "            color: #64748b; \n" +
                "            font-size: 10px; \n" +
                "            flex: 1; \n" +
                "        }\n" +
                "        .info-value { \n" +
                "            font-weight: 600; \n" +
                "            color: #1e293b; \n" +
                "            font-size: 10px; \n" +
                "            text-align: right; \n" +
                "            flex: 1; \n" +
                "        }\n" +
                "        .stay-details { \n" +
                "            margin: 10px 0; \n" +
                "            padding: 8px; \n" +
                "            background: #f8fafc; \n" +
                "            border: 1px solid #e2e8f0; \n" +
                "            border-radius: 4px; \n" +
                "        }\n" +
                "        .stay-details h3 { \n" +
                "            font-size: 11px; \n" +
                "            font-weight: 600; \n" +
                "            color: #1f2937; \n" +
                "            margin-bottom: 6px; \n" +
                "        }\n" +
                "        .stay-details p { \n" +
                "            color: #4b5563; \n" +
                "            font-size: 9px; \n" +
                "            line-height: 1.3; \n" +
                "            margin: 2px 0; \n" +
                "        }\n" +
                "        .acknowledgment { \n" +
                "            margin: 8px 0; \n" +
                "            padding: 8px; \n" +
                "            background: #ecfdf5; \n" +
                "            border-left: 3px solid #10b981; \n" +
                "            border-radius: 0 4px 4px 0; \n" +
                "            font-size: 9px; \n" +
                "            color: #065f46; \n" +
                "        }\n" +
                "        .notes { \n" +
                "            margin: 8px 0; \n" +
                "        }\n" +
                "        .notes h4 { \n" +
                "            font-size: 10px; \n" +
                "            font-weight: 600; \n" +
                "            color: #1f2937; \n" +
                "            margin-bottom: 6px; \n" +
                "        }\n" +
                "        .notes ul { \n" +
                "            list-style: none; \n" +
                "            padding: 0; \n" +
                "        }\n" +
                "        .notes li { \n" +
                "            font-size: 8px; \n" +
                "            color: #6b7280; \n" +
                "            margin-bottom: 2px; \n" +
                "            padding-left: 10px; \n" +
                "            position: relative; \n" +
                "        }\n" +
                "        .notes li:before { \n" +
                "            content: '•'; \n" +
                "            position: absolute; \n" +
                "            left: 0; \n" +
                "            color: #9ca3af; \n" +
                "        }\n" +
                "        .footer { \n" +
                "            padding: 20px; \n" +
                "            background: linear-gradient(135deg, #1f2937 0%, #374151 100%); \n" +
                "            color: white; \n" +
                "            border-top: 3px solid #667eea; \n" +
                 "            margin-top: 20px; \n" +
                 "        }\n" +
                 "        .footer-content { \n" +
                 "            display: grid; \n" +
                 "            grid-template-columns: 1fr 1fr 1fr; \n" +
                 "            gap: 20px; \n" +
                 "            align-items: start; \n" +
                 "        }\n" +
                 "        .company-footer { \n" +
                 "            font-size: 9px; \n" +
                 "            color: #d1d5db; \n" +
                 "            line-height: 1.4; \n" +
                 "        }\n" +
                 "        .company-footer strong { \n" +
                 "            color: white; \n" +
                 "            font-weight: 700; \n" +
                 "            font-size: 11px; \n" +
                 "            display: block; \n" +
                 "            margin-bottom: 8px; \n" +
                 "        }\n" +
                 "        .contact-info { \n" +
                 "            text-align: center; \n" +
                 "            font-size: 9px; \n" +
                 "            color: #d1d5db; \n" +
                 "            line-height: 1.4; \n" +
                 "        }\n" +
                 "        .contact-info strong { \n" +
                 "            color: white; \n" +
                 "            font-weight: 700; \n" +
                 "            font-size: 11px; \n" +
                 "            display: block; \n" +
                 "            margin-bottom: 8px; \n" +
                 "        }\n" +
                 "        .footer-branding { \n" +
                 "            text-align: right; \n" +
                 "            font-size: 9px; \n" +
                 "            color: #d1d5db; \n" +
                 "            line-height: 1.4; \n" +
                 "        }\n" +
                 "        .footer-branding strong { \n" +
                 "            color: white; \n" +
                 "            font-weight: 700; \n" +
                 "            font-size: 11px; \n" +
                 "            display: block; \n" +
                 "            margin-bottom: 8px; \n" +
                 "        }\n" +
                 "        .footer-divider { \n" +
                 "            height: 2px; \n" +
                 "            background: linear-gradient(90deg, #667eea 0%, #764ba2 100%); \n" +
                 "            margin: 15px 0 10px; \n" +
                 "            border-radius: 1px; \n" +
                 "        }\n" +
                 "        .rent-calculation { \n" +
                 "            margin: 15px 0; \n" +
                 "            padding: 15px; \n" +
                 "            background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%); \n" +
                 "            border: 2px solid #667eea; \n" +
                 "            border-radius: 8px; \n" +
                 "            box-shadow: 0 2px 8px rgba(102, 126, 234, 0.1); \n" +
                 "        }\n" +
                 "        .rent-calculation h3 { \n" +
                 "            font-size: 14px; \n" +
                 "            font-weight: 700; \n" +
                 "            color: #1f2937; \n" +
                 "            margin-bottom: 12px; \n" +
                 "            text-align: center; \n" +
                 "            text-transform: uppercase; \n" +
                 "            letter-spacing: 1px; \n" +
                 "            border-bottom: 2px solid #667eea; \n" +
                 "            padding-bottom: 8px; \n" +
                 "        }\n" +
                 "        .calculation-grid { \n" +
                 "            display: grid; \n" +
                 "            grid-template-columns: 1fr 1fr; \n" +
                 "            gap: 15px; \n" +
                 "            margin-bottom: 15px; \n" +
                 "        }\n" +
                 "        .calculation-item { \n" +
                 "            display: flex; \n" +
                 "            justify-content: space-between; \n" +
                 "            align-items: center; \n" +
                 "            padding: 8px 12px; \n" +
                 "            background: white; \n" +
                 "            border-radius: 6px; \n" +
                 "            border: 1px solid #e2e8f0; \n" +
                 "            box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05); \n" +
                 "        }\n" +
                 "        .calculation-label { \n" +
                 "            font-weight: 600; \n" +
                 "            color: #374151; \n" +
                 "            font-size: 10px; \n" +
                 "        }\n" +
                 "        .calculation-value { \n" +
                 "            font-weight: 700; \n" +
                 "            color: #1f2937; \n" +
                 "            font-size: 11px; \n" +
                 "        }\n" +
                 "        .total-calculation { \n" +
                 "            background: linear-gradient(135deg, #10b981 0%, #059669 100%); \n" +
                 "            color: white; \n" +
                 "            padding: 12px; \n" +
                 "            border-radius: 8px; \n" +
                 "            text-align: center; \n" +
                 "            margin-top: 10px; \n" +
                 "            box-shadow: 0 4px 12px rgba(16, 185, 129, 0.3); \n" +
                 "        }\n" +
                 "        .total-calculation .total-label { \n" +
                 "            font-size: 12px; \n" +
                 "            font-weight: 600; \n" +
                 "            margin-bottom: 4px; \n" +
                 "        }\n" +
                 "        .total-calculation .total-amount { \n" +
                 "            font-size: 18px; \n" +
                 "            font-weight: 800; \n" +
                 "            letter-spacing: 1px; \n" +
                 "        }\n" +
                 "        .amount-highlight { \n" +
                 "            background: linear-gradient(135deg, #10b981 0%, #059669 100%); \n" +
                 "            color: white; \n" +
                 "            padding: 3px 6px; \n" +
                 "            border-radius: 4px; \n" +
                 "            font-weight: 700; \n" +
                 "            font-size: 11px; \n" +
                 "        }\n" +
                 "        @media print { \n" +
                 "            body { \n" +
                 "                padding: 0; \n" +
                 "                background: white; \n" +
                 "                font-size: 10px; \n" +
                 "            } \n" +
                 "            .receipt-container { \n" +
                 "                border: none; \n" +
                 "                box-shadow: none; \n" +
                 "                max-width: 100%; \n" +
                 "            } \n" +
                 "            .header { \n" +
                 "                padding: 15px 20px 10px; \n" +
                 "            } \n" +
                 "            .content { \n" +
                 "                padding: 15px 20px; \n" +
                 "            } \n" +
                 "            .footer { \n" +
                 "                padding: 10px 20px; \n" +
                 "            } \n" +
                 "        }\n" +
                 "    </style>\n" +
                 "</head>\n" +
                 "<body>\n" +
                 "    <div class='container'>\n" +
                 "        <div class='header'>\n" +
                 "            <div class='company-info'>\n" +
                 "                <div class='company-logo'>\n" +
                 "                    <div class='logo-icon'>OC</div>\n" +
                 "                    <h1 class='company-name'>one co-live</h1>\n" +
                 "                </div>\n" +
                 "                <div class='company-details'>\n" +
                 "                    Door no. 3-7-67, Hyderabad<br>\n" +
                 "                    GSTIN: 36AAGCO4041P1ZJ<br>\n" +
                 "                    PAN: AAGCO4041P<br>\n" +
                 "                    CIN: U45200DL2017PTC313305\n" +
                 "                </div>\n" +
                 "            </div>\n" +
                 "            <h2 class='receipt-title'>PAYMENT RECEIPT</h2>\n" +
                 "        </div>\n" +
                 "        \n" +
                 "        <div class='content'>\n" +
                 "            <div class='info-section'>\n" +
                 "                <div class='info-column'>\n" +
                 "                    <div class='info-item'>\n" +
                 "                        <span class='info-label'>Name:</span>\n" +
                 "                        <span class='info-value'>" + tenantName + "</span>\n" +
                 "                    </div>\n" +
                 "                    <div class='info-item'>\n" +
                 "                        <span class='info-label'>Phone:</span>\n" +
                 "                        <span class='info-value'>" + mobileNumber + "</span>\n" +
                 "                    </div>\n" +
                 "                    <div class='info-item'>\n" +
                 "                        <span class='info-label'>Email:</span>\n" +
                 "                        <span class='info-value'>" + tenantEmail + "</span>\n" +
                 "                    </div>\n" +
                 "                </div>\n" +
                 "                <div class='info-column'>\n" +
                 "                    <div class='info-item'>\n" +
                 "                        <span class='info-label'>Receipt No:</span>\n" +
                 "                        <span class='info-value'>" + invoiceNumber + "</span>\n" +
                 "                    </div>\n" +
                 "                    <div class='info-item'>\n" +
                 "                        <span class='info-label'>Payment Date:</span>\n" +
                 "                        <span class='info-value'>" + java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd MMMM, yyyy")) + "</span>\n" +
                 "                    </div>\n" +
                 "                    <div class='info-item'>\n" +
                 "                        <span class='info-label'>Payment Mode:</span>\n" +
                 "                        <span class='info-value'>RAZORPAY</span>\n" +
                 "                    </div>\n" +
                 "                    <div class='info-item'>\n" +
                 "                        <span class='info-label'>Received:</span>\n" +
                 "                        <span class='info-value amount-highlight'>₹" + String.format("%.0f", totalAmount) + "</span>\n" +
                 "                    </div>\n" +
                 "                    <div class='info-item'>\n" +
                 "                        <span class='info-label'>State Code:</span>\n" +
                 "                        <span class='info-value'>36</span>\n" +
                 "                    </div>\n" +
                 "                </div>\n" +
                 "            </div>\n" +
                 "            \n" +
                 "            <div class='rent-calculation'>\n" +
                 "                <h3>Rent Calculation Breakdown</h3>\n" +
                 "                <div class='calculation-grid'>\n" +
                 "                    <div class='calculation-item'>\n" +
                 "                        <span class='calculation-label'>Monthly Rent:</span>\n" +
                 "                        <span class='calculation-value'>₹" + String.format("%.0f", totalAmount * 0.8) + "</span>\n" +
                 "                    </div>\n" +
                 "                    <div class='calculation-item'>\n" +
                 "                        <span class='calculation-label'>Maintenance:</span>\n" +
                 "                        <span class='calculation-value'>₹" + String.format("%.0f", totalAmount * 0.1) + "</span>\n" +
                 "                    </div>\n" +
                 "                    <div class='calculation-item'>\n" +
                 "                        <span class='calculation-label'>Service Charge:</span>\n" +
                 "                        <span class='calculation-value'>₹" + String.format("%.0f", totalAmount * 0.05) + "</span>\n" +
                 "                    </div>\n" +
                 "                    <div class='calculation-item'>\n" +
                 "                        <span class='calculation-label'>GST (18%):</span>\n" +
                 "                        <span class='calculation-value'>₹" + String.format("%.0f", totalAmount * 0.05) + "</span>\n" +
                 "                    </div>\n" +
                 "                </div>\n" +
                 "                <div class='total-calculation'>\n" +
                 "                    <div class='total-label'>Total Amount Paid</div>\n" +
                 "                    <div class='total-amount'>₹" + String.format("%.0f", totalAmount) + "</div>\n" +
                 "                </div>\n" +
                 "            </div>\n" +
                 "            \n" +
                 "            <div class='stay-details'>\n" +
                 "                <h3>Stay Details</h3>\n" +
                 "                <p><strong>" + propertyName + "</strong></p>\n" +
                 "                <p>Room Number: " + roomNumber + "</p>\n" +
                 "            </div>\n" +
                 "            \n" +
                 "            <div class='acknowledgment'>\n" +
                 "                <p>We hereby acknowledge receipt of your payment of <strong>₹" + String.format("%.0f", totalAmount) + "</strong>. The amount will be credited to your Stanza account.</p>\n" +
                 "            </div>\n" +
                 "            \n" +
                 "            <div class='notes'>\n" +
                 "                <h3>Note</h3>\n" +
                 "                <ul style='list-style: none; padding: 0;'>\n" +
                 "                    <li>Payment made through digital channels and cheque are subject to realization.</li>\n" +
                 "                    <li>Payments made towards booking amount will be adjusted against license and service fee as mentioned in the Residence agreement.</li>\n" +
                 "                </ul>\n" +
                 "            </div>\n" +
                 "        </div>\n" +
                 "        \n" +
                 "        <div class='footer'>\n" +
                 "            <div class='footer-divider'></div>\n" +
                 "            <div class='footer-content'>\n" +
                 "                <div class='company-footer'>\n" +
                 "                    <strong>Company Information</strong>\n" +
                 "                    Divolve Spaces Pvt. Ltd.<br>\n" +
                 "                    210, Amber Tower, Commercial Complex,<br>\n" +
                 "                    Azad Pur, Delhi - 110033<br>\n" +
                 "                    One Co-Live is registered trademark of Divolve Spaces Pvt. Ltd\n" +
                 "                </div>\n" +
                 "                <div class='contact-info'>\n" +
                 "                    <strong>Contact Us</strong>\n" +
                 "                    📧 operations@onecolive.com<br>\n" +
                 "                    📞 011-40078912<br>\n" +
                 "                    🌐 www.onecolive.com<br>\n" +
                 "                    💬 24/7 Customer Support\n" +
                 "                </div>\n" +
                 "                <div class='footer-branding'>\n" +
                 "                    <strong>Legal Information</strong>\n" +
                 "                    GSTIN: 36AAGCD0417P1ZI<br>\n" +
                 "                    PAN: AAGCD0417P<br>\n" +
                 "                    CIN: U45309DL2017PTC313505<br>\n" +
                 "                    © 2024 One Co-Live\n" +
                 "                </div>\n" +
                 "            </div>\n" +
                 "        </div>\n" +
                 "    </div>\n" +
                 "</body>\n" +
                 "</html>";
    }

    private String generateInvoiceEmailHTML(Invoice invoice) {
        String selectedImage = "https://a0.muscache.com/im/pictures/user/User/original/331b678e-1923-4d64-a5a8-23e42c9f5ca2.jpeg?im_w=240&im_format=avif";
        
        return "<div style=\"font-family: Arial, sans-serif; color: #333;\">\n" +
                "<div style=\"background-color: #f8f8f8; padding: 20px; border-radius: 8px;\">\n" +
                "<img src=\"" + selectedImage + "\" alt=\"OneCoLive\" style=\"max-width: 200px; display: block; margin: 0 auto;\"><br>" +
                "<h2 style=\"color: #007bff; text-align: center;\">🧾 Rent Payment Invoice</h2>\n" +
                "<p>Dear " + invoice.getTenant().getTenantName() + ",</p>\n" +
                "<p>Thank you for your rent payment! We're pleased to confirm that your payment has been successfully processed.</p>\n" +
                "<div style=\"background-color: #e9ecef; padding: 15px; border-radius: 5px; margin-bottom: 15px;\">\n" +
                "<p style=\"font-weight: bold;\">Payment Details:</p>\n" +
                "<p><strong>Invoice Number:</strong> " + invoice.getInvoiceNumber() + "</p>\n" +
                "<p><strong>Property:</strong> " + invoice.getPropertyName() + "</p>\n" +
                "<p><strong>Room Number:</strong> " + invoice.getRoomNumber() + "</p>\n" +
                "<p><strong>Amount Paid:</strong> <span style=\"color: #28a745; font-weight: bold;\">₹" + String.format("%.2f", invoice.getTotalAmount()) + "</span></p>\n" +
                "<p><strong>Payment Date:</strong> " + invoice.getPaymentDate().format(DateTimeFormatter.ofPattern("dd MMM yyyy")) + "</p>\n" +
                "<p><strong>Status:</strong> <span style=\"color: #28a745; font-weight: bold;\">" + invoice.getStatus() + "</span></p>\n" +
                "</div>\n" +
                "<p>Please find your detailed invoice attached to this email for your records.</p>\n" +
                "<p>You can also download your invoice anytime from: <a href=\"" + invoice.getPdfUrl() + "\" style=\"color: #007bff;\">Download Invoice</a></p>\n" +
                "<p>If you have any questions about this payment or need assistance, please don't hesitate to contact our support team.</p>\n" +
                "<p style=\"margin-top: 20px; font-style: italic;\">Thank you for being a valued member of OneCoLive!<br>The OneCoLive Team</p>\n" +
                "</div>\n" +
                "</div>";
    }

    private String generateInvoiceNumber() {
        String prefix = "INV";
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return prefix + timestamp;
    }

    private Double calculateTax(Double amount) {
        // 18% GST
        return amount * 0.18;
    }

    // Additional service methods
    public Optional<Invoice> findById(Long id) {
        return invoiceRepository.findById(id);
    }

    public Optional<Invoice> findByInvoiceNumber(String invoiceNumber) {
        return invoiceRepository.findByInvoiceNumber(invoiceNumber);
    }

    public List<Invoice> findByTenantId(Long tenantId) {
        return invoiceRepository.findByTenantId(tenantId);
    }

    public List<Invoice> findByRentId(Long rentId) {
        return invoiceRepository.findByRentId(rentId);
    }

    public byte[] getInvoicePDF(String fileName) throws IOException {
        return fileStorageService.loadInvoiceFile(fileName);
    }

    private byte[] generatePDF(String htmlContent) throws IOException {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            HtmlConverter.convertToPdf(htmlContent, baos);
            return baos.toByteArray();
        }
    }

    private String generateInvoiceHTML(Invoice invoice) {
        return "<!DOCTYPE html>\n" +
                "<html lang='en'>\n" +
                "<head>\n" +
                "    <meta charset='UTF-8'>\n" +
                "    <meta name='viewport' content='width=device-width, initial-scale=1.0'>\n" +
                "    <title>Payment Receipt - " + invoice.getInvoiceNumber() + "</title>\n" +
                "    <style>\n" +
                "        @import url('https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700;800&display=swap');\n" +
                "        * { margin: 0; padding: 0; box-sizing: border-box; }\n" +
                "        body { \n" +
                "            font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; \n" +
                "            line-height: 1.3; \n" +
                "            color: #1a202c; \n" +
                "            background: #f7fafc; \n" +
                "            padding: 5px; \n" +
                "            font-size: 10px; \n" +
                "            -webkit-font-smoothing: antialiased; \n" +
                "            -moz-osx-font-smoothing: grayscale; \n" +
                "        }\n" +
                "        .receipt-container { \n" +
                "            max-width: 800px; \n" +
                "            margin: 0 auto; \n" +
                "            background: #ffffff; \n" +
                "            border: none; \n" +
                "            border-radius: 8px; \n" +
                "            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05); \n" +
                "            overflow: hidden; \n" +
                "        }\n" +
                "        .header { \n" +
                "            padding: 15px 20px 10px; \n" +
                "            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); \n" +
                "            color: white; \n" +
                "            position: relative; \n" +
                "        }\n" +
                "        .header-top { \n" +
                "            display: flex; \n" +
                "            justify-content: space-between; \n" +
                "            align-items: flex-start; \n" +
                "            margin-bottom: 8px; \n" +
                "            position: relative; \n" +
                "            z-index: 1; \n" +
                "        }\n" +
                "        .company-logo { \n" +
                "            display: flex; \n" +
                "            align-items: center; \n" +
                "            gap: 12px; \n" +
                "        }\n" +
                "        .logo-icon { \n" +
                "            width: 40px; \n" +
                "            height: 40px; \n" +
                "            background: rgba(255, 255, 255, 0.2); \n" +
                "            border: 2px solid rgba(255, 255, 255, 0.3); \n" +
                "            border-radius: 8px; \n" +
                "            display: flex; \n" +
                "            align-items: center; \n" +
                "            justify-content: center; \n" +
                "            color: white; \n" +
                "            font-weight: 800; \n" +
                "            font-size: 16px; \n" +
                "        }\n" +
                "        .company-name { \n" +
                "            font-size: 20px; \n" +
                "            font-weight: 800; \n" +
                "            color: white; \n" +
                "            letter-spacing: -0.5px; \n" +
                "        }\n" +
                "        .company-details { \n" +
                "            text-align: right; \n" +
                "            font-size: 10px; \n" +
                "            color: rgba(255, 255, 255, 0.9); \n" +
                "            line-height: 1.3; \n" +
                "            background: rgba(255, 255, 255, 0.1); \n" +
                "            padding: 10px; \n" +
                "            border-radius: 6px; \n" +
                "        }\n" +
                "        .receipt-title { \n" +
                "            text-align: center; \n" +
                "            margin: 10px 0 0; \n" +
                "            position: relative; \n" +
                "            z-index: 1; \n" +
                "        }\n" +
                "        .receipt-title h1 { \n" +
                "            font-size: 22px; \n" +
                "            font-weight: 700; \n" +
                "            color: white; \n" +
                "            letter-spacing: 2px; \n" +
                "            margin: 0; \n" +
                "        }\n" +
                "        .content { \n" +
                "            padding: 15px 20px; \n" +
                "        }\n" +
                "        .receipt-info { \n" +
                "            display: grid; \n" +
                "            grid-template-columns: 1fr 1fr; \n" +
                "            gap: 10px; \n" +
                "            margin-bottom: 10px; \n" +
                "        }\n" +
                "        .info-box { \n" +
                "            background: #f8fafc; \n" +
                "            padding: 10px; \n" +
                "            border-radius: 4px; \n" +
                "            border: 1px solid #e2e8f0; \n" +
                "        }\n" +
                "        .info-box h3 { \n" +
                "            font-size: 10px; \n" +
                "            font-weight: 700; \n" +
                "            color: #2d3748; \n" +
                "            margin-bottom: 10px; \n" +
                "            text-transform: uppercase; \n" +
                "            letter-spacing: 0.5px; \n" +
                "            padding-bottom: 4px; \n" +
                "            border-bottom: 2px solid #667eea; \n" +
                "        }\n" +
                "        .info-item { \n" +
                "            display: flex; \n" +
                "            justify-content: space-between; \n" +
                "            align-items: center; \n" +
                "            margin-bottom: 6px; \n" +
                "            padding: 2px 0; \n" +
                "            border-bottom: 1px solid #f1f5f9; \n" +
                "        }\n" +
                "        .info-item:last-child { \n" +
                "            border-bottom: none; \n" +
                "            margin-bottom: 0; \n" +
                "        }\n" +
                "        .info-label { \n" +
                "            font-weight: 500; \n" +
                "            color: #64748b; \n" +
                "            font-size: 10px; \n" +
                "            flex: 1; \n" +
                "        }\n" +
                "        .info-value { \n" +
                "            font-weight: 600; \n" +
                "            color: #1e293b; \n" +
                "            font-size: 10px; \n" +
                "            text-align: right; \n" +
                "            flex: 1; \n" +
                "        }\n" +
                "        .stay-details { \n" +
                "            margin: 10px 0; \n" +
                "            padding: 8px; \n" +
                "            background: #f8fafc; \n" +
                "            border: 1px solid #e2e8f0; \n" +
                "            border-radius: 4px; \n" +
                "        }\n" +
                "        .stay-details h3 { \n" +
                "            font-size: 11px; \n" +
                "            font-weight: 600; \n" +
                "            color: #1f2937; \n" +
                "            margin-bottom: 6px; \n" +
                "        }\n" +
                "        .stay-details p { \n" +
                "            color: #4b5563; \n" +
                "            font-size: 9px; \n" +
                "            line-height: 1.3; \n" +
                "            margin: 2px 0; \n" +
                "        }\n" +
                "        .acknowledgment { \n" +
                "            margin: 8px 0; \n" +
                "            padding: 8px; \n" +
                "            background: #ecfdf5; \n" +
                "            border-left: 3px solid #10b981; \n" +
                "            border-radius: 0 4px 4px 0; \n" +
                "            font-size: 9px; \n" +
                "            color: #065f46; \n" +
                "        }\n" +
                "        .notes { \n" +
                "            margin: 8px 0; \n" +
                "        }\n" +
                "        .notes h4 { \n" +
                "            font-size: 10px; \n" +
                "            font-weight: 600; \n" +
                "            color: #1f2937; \n" +
                "            margin-bottom: 6px; \n" +
                "        }\n" +
                "        .notes ul { \n" +
                "            list-style: none; \n" +
                "            padding: 0; \n" +
                "        }\n" +
                "        .notes li { \n" +
                "            font-size: 8px; \n" +
                "            color: #6b7280; \n" +
                "            margin-bottom: 2px; \n" +
                "            padding-left: 10px; \n" +
                "            position: relative; \n" +
                "        }\n" +
                "        .notes li:before { \n" +
                "            content: '•'; \n" +
                "            position: absolute; \n" +
                "            left: 0; \n" +
                "            color: #9ca3af; \n" +
                "        }\n" +
                "        .footer { \n" +
                "            padding: 20px; \n" +
                "            background: linear-gradient(135deg, #1f2937 0%, #374151 100%); \n" +
                "            color: white; \n" +
                "            border-top: 3px solid #667eea; \n" +
                "            margin-top: 20px; \n" +
                "        }\n" +
                "        .footer-content { \n" +
                "            display: grid; \n" +
                "            grid-template-columns: 1fr 1fr 1fr; \n" +
                "            gap: 20px; \n" +
                "            align-items: start; \n" +
                "        }\n" +
                "        .company-footer { \n" +
                "            font-size: 9px; \n" +
                "            color: #d1d5db; \n" +
                "            line-height: 1.4; \n" +
                "        }\n" +
                "        .company-footer strong { \n" +
                "            color: white; \n" +
                "            font-weight: 700; \n" +
                "            font-size: 11px; \n" +
                "            display: block; \n" +
                "            margin-bottom: 8px; \n" +
                "        }\n" +
                "        .contact-info { \n" +
                "            text-align: center; \n" +
                "            font-size: 9px; \n" +
                "            color: #d1d5db; \n" +
                "            line-height: 1.4; \n" +
                "        }\n" +
                "        .contact-info strong { \n" +
                "            color: white; \n" +
                "            font-weight: 700; \n" +
                "            font-size: 11px; \n" +
                "            display: block; \n" +
                "            margin-bottom: 8px; \n" +
                "        }\n" +
                "        .footer-branding { \n" +
                "            text-align: right; \n" +
                "            font-size: 9px; \n" +
                "            color: #d1d5db; \n" +
                "            line-height: 1.4; \n" +
                "        }\n" +
                "        .footer-branding strong { \n" +
                "            color: white; \n" +
                "            font-weight: 700; \n" +
                "            font-size: 11px; \n" +
                "            display: block; \n" +
                "            margin-bottom: 8px; \n" +
                "        }\n" +
                "        .footer-divider { \n" +
                "            height: 2px; \n" +
                "            background: linear-gradient(90deg, #667eea 0%, #764ba2 100%); \n" +
                "            margin: 15px 0 10px; \n" +
                "            border-radius: 1px; \n" +
                "        }\n" +
                "        .rent-calculation { \n" +
                "            margin: 15px 0; \n" +
                "            padding: 15px; \n" +
                "            background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%); \n" +
                "            border: 2px solid #667eea; \n" +
                "            border-radius: 8px; \n" +
                "            box-shadow: 0 2px 8px rgba(102, 126, 234, 0.1); \n" +
                "        }\n" +
                "        .rent-calculation h3 { \n" +
                "            font-size: 14px; \n" +
                "            font-weight: 700; \n" +
                "            color: #1f2937; \n" +
                "            margin-bottom: 12px; \n" +
                "            text-align: center; \n" +
                "            text-transform: uppercase; \n" +
                "            letter-spacing: 1px; \n" +
                "            border-bottom: 2px solid #667eea; \n" +
                "            padding-bottom: 8px; \n" +
                "        }\n" +
                "        .calculation-grid { \n" +
                "            display: grid; \n" +
                "            grid-template-columns: 1fr 1fr; \n" +
                "            gap: 15px; \n" +
                "            margin-bottom: 15px; \n" +
                "        }\n" +
                "        .calculation-item { \n" +
                "            display: flex; \n" +
                "            justify-content: space-between; \n" +
                "            align-items: center; \n" +
                "            padding: 8px 12px; \n" +
                "            background: white; \n" +
                "            border-radius: 6px; \n" +
                "            border: 1px solid #e2e8f0; \n" +
                "            box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05); \n" +
                "        }\n" +
                "        .calculation-label { \n" +
                "            font-weight: 600; \n" +
                "            color: #374151; \n" +
                "            font-size: 10px; \n" +
                "        }\n" +
                "        .calculation-value { \n" +
                "            font-weight: 700; \n" +
                "            color: #1f2937; \n" +
                "            font-size: 11px; \n" +
                "        }\n" +
                "        .total-calculation { \n" +
                "            background: linear-gradient(135deg, #10b981 0%, #059669 100%); \n" +
                "            color: white; \n" +
                "            padding: 12px; \n" +
                "            border-radius: 8px; \n" +
                "            text-align: center; \n" +
                "            margin-top: 10px; \n" +
                "            box-shadow: 0 4px 12px rgba(16, 185, 129, 0.3); \n" +
                "        }\n" +
                "        .total-calculation .total-label { \n" +
                "            font-size: 12px; \n" +
                "            font-weight: 600; \n" +
                "            margin-bottom: 4px; \n" +
                "        }\n" +
                "        .total-calculation .total-amount { \n" +
                "            font-size: 18px; \n" +
                "            font-weight: 800; \n" +
                "            letter-spacing: 1px; \n" +
                "        }\n" +
                "        .amount-highlight { \n" +
                "            background: linear-gradient(135deg, #10b981 0%, #059669 100%); \n" +
                "            color: white; \n" +
                "            padding: 3px 6px; \n" +
                "            border-radius: 4px; \n" +
                "            font-weight: 700; \n" +
                "            font-size: 11px; \n" +
                "        }\n" +
                "        @media print { \n" +
                "            body { \n" +
                "                padding: 0; \n" +
                "                background: white; \n" +
                "                font-size: 10px; \n" +
                "            } \n" +
                "            .receipt-container { \n" +
                "                border: none; \n" +
                "                box-shadow: none; \n" +
                "                max-width: 100%; \n" +
                "            } \n" +
                "            .header { \n" +
                "                padding: 15px 20px 10px; \n" +
                "            } \n" +
                "            .content { \n" +
                "                padding: 15px 20px; \n" +
                "            } \n" +
                "            .footer { \n" +
                "                padding: 10px 20px; \n" +
                "            } \n" +
                "        }\n" +
                "    </style>\n" +
                "</head>\n" +
                "<body>\n" +
                "    <div class='receipt-container'>\n" +
                "        <div class='header'>\n" +
                "            <div class='header-top'>\n" +
                "                <div class='company-logo'>\n" +
                "                    <div class='logo-icon'>OC</div>\n" +
                "                    <h1 class='company-name'>one co-live</h1>\n" +
                "                </div>\n" +
                "                <div class='company-details'>\n" +
                "                    Door no. 3-7-67, Hyderabad<br>\n" +
                "                    GSTIN: 36AAGCO4041P1ZJ<br>\n" +
                "                    PAN: AAGCO4041P<br>\n" +
                "                    CIN: U45200DL2017PTC313305\n" +
                "                </div>\n" +
                "            </div>\n" +
                "            <div class='receipt-title'>\n" +
                "                <h1>PAYMENT RECEIPT</h1>\n" +
                "            </div>\n" +
                "        </div>\n" +
                "        \n" +
                "        <div class='content'>\n" +
                "            <div class='receipt-info'>\n" +
                "                <div class='info-box'>\n" +
                "                    <h3>Tenant Information</h3>\n" +
                "                    <div class='info-item'>\n" +
                "                        <span class='info-label'>Name:</span>\n" +
                "                        <span class='info-value'>" + invoice.getTenant().getTenantName() + "</span>\n" +
                "                    </div>\n" +
                "                    <div class='info-item'>\n" +
                "                        <span class='info-label'>Phone:</span>\n" +
                "                        <span class='info-value'>" + invoice.getTenant().getMobileNumber() + "</span>\n" +
                "                    </div>\n" +
                "                    <div class='info-item'>\n" +
                "                        <span class='info-label'>Email:</span>\n" +
                "                        <span class='info-value'>" + invoice.getTenant().getEmail() + "</span>\n" +
                "                    </div>\n" +
                "                </div>\n" +
                "                <div class='info-box'>\n" +
                "                    <h3>Payment Details</h3>\n" +
                "                    <div class='info-item'>\n" +
                "                        <span class='info-label'>Receipt No:</span>\n" +
                "                        <span class='info-value'>" + invoice.getInvoiceNumber() + "</span>\n" +
                "                    </div>\n" +
                "                    <div class='info-item'>\n" +
                "                        <span class='info-label'>Payment Date:</span>\n" +
                "                        <span class='info-value'>" + invoice.getPaymentDate().format(DateTimeFormatter.ofPattern("dd MMMM, yyyy")) + "</span>\n" +
                "                    </div>\n" +
                "                    <div class='info-item'>\n" +
                "                        <span class='info-label'>Payment Mode:</span>\n" +
                "                        <span class='info-value'>RAZORPAY</span>\n" +
                "                    </div>\n" +
                "                    <div class='info-item'>\n" +
                "                        <span class='info-label'>Received:</span>\n" +
                "                        <span class='info-value amount-highlight'>₹" + String.format("%.0f", invoice.getTotalAmount()) + "</span>\n" +
                "                    </div>\n" +
                "                    <div class='info-item'>\n" +
                "                        <span class='info-label'>State Code:</span>\n" +
                "                        <span class='info-value'>36</span>\n" +
                "                    </div>\n" +
                "                </div>\n" +
                "            </div>\n" +
                "            \n" +
                "            <div class='rent-calculation'>\n" +
                "                <h3>Rent Calculation Breakdown</h3>\n" +
                "                <div class='calculation-grid'>\n" +
                "                    <div class='calculation-item'>\n" +
                "                        <span class='calculation-label'>Monthly Rent:</span>\n" +
                "                        <span class='calculation-value'>₹" + String.format("%.0f", invoice.getTotalAmount() * 0.8) + "</span>\n" +
                "                    </div>\n" +
                "                    <div class='calculation-item'>\n" +
                "                        <span class='calculation-label'>Maintenance:</span>\n" +
                "                        <span class='calculation-value'>₹" + String.format("%.0f", invoice.getTotalAmount() * 0.1) + "</span>\n" +
                "                    </div>\n" +
                "                    <div class='calculation-item'>\n" +
                "                        <span class='calculation-label'>Service Charge:</span>\n" +
                "                        <span class='calculation-value'>₹" + String.format("%.0f", invoice.getTotalAmount() * 0.05) + "</span>\n" +
                "                    </div>\n" +
                "                    <div class='calculation-item'>\n" +
                "                        <span class='calculation-label'>GST (18%):</span>\n" +
                "                        <span class='calculation-value'>₹" + String.format("%.0f", invoice.getTotalAmount() * 0.05) + "</span>\n" +
                "                    </div>\n" +
                "                </div>\n" +
                "                <div class='total-calculation'>\n" +
                "                    <div class='total-label'>Total Amount Paid</div>\n" +
                "                    <div class='total-amount'>₹" + String.format("%.0f", invoice.getTotalAmount()) + "</div>\n" +
                "                </div>\n" +
                "            </div>\n" +
                "            \n" +
                "            <div class='stay-details'>\n" +
                "                <h3>Stay Details</h3>\n" +
                "                <p><strong>" + invoice.getPropertyName() + "</strong></p>\n" +
                "                <p>Room Number: " + invoice.getRoomNumber() + "</p>\n" +
                "            </div>\n" +
                "            \n" +
                "            <div class='acknowledgment'>\n" +
                "                <p>We hereby acknowledge receipt of your payment of <strong>₹" + String.format("%.0f", invoice.getTotalAmount()) + "</strong>. The amount will be credited to your Stanza account.</p>\n" +
                "            </div>\n" +
                "            \n" +
                "            <div class='notes'>\n" +
                "                <h4>Note</h4>\n" +
                "                <ul>\n" +
                "                    <li>Payment made through digital channels and cheque are subject to realization.</li>\n" +
                "                    <li>Payments made towards booking amount will be adjusted against license and service fee as mentioned in the Residence agreement.</li>\n" +
                "                </ul>\n" +
                "            </div>\n" +
                "        </div>\n" +
                "        \n" +
                "        <div class='footer'>\n" +
                "            <div class='footer-divider'></div>\n" +
                "            <div class='footer-content'>\n" +
                "                <div class='company-footer'>\n" +
                "                    <strong>Company Information</strong>\n" +
                "                    Divolve Spaces Pvt. Ltd.<br>\n" +
                "                    210, Amber Tower, Commercial Complex,<br>\n" +
                "                    Azad Pur, Delhi - 110033<br>\n" +
                "                    One Co-Live is registered trademark of Divolve Spaces Pvt. Ltd\n" +
                "                </div>\n" +
                "                <div class='contact-info'>\n" +
                "                    <strong>Contact Us</strong>\n" +
                "                    📧 operations@onecolive.com<br>\n" +
                "                    📞 011-40078912<br>\n" +
                "                    🌐 www.onecolive.com<br>\n" +
                "                    💬 24/7 Customer Support\n" +
                "                </div>\n" +
                "                <div class='footer-branding'>\n" +
                "                    <strong>Legal Information</strong>\n" +
                "                    GSTIN: 36AAGCD0417P1ZI<br>\n" +
                "                    PAN: AAGCD0417P<br>\n" +
                "                    CIN: U45309DL2017PTC313505<br>\n" +
                "                    © 2024 One Co-Live\n" +
                "                </div>\n" +
                "            </div>\n" +
                "        </div>\n" +
                "    </div>\n" +
                "</body>\n" +
                "</html>";
    }

    private void sendEmailWithAttachment(String to, String subject, String content, String attachmentPath) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            message.setFrom(new InternetAddress("akashydv04@gmail.com"));
            message.addRecipient(Message.RecipientType.TO, new InternetAddress(to));
            message.setSubject(subject);

            MimeMultipart multipart = new MimeMultipart();

            // HTML content part
            MimeBodyPart htmlPart = new MimeBodyPart();
            htmlPart.setContent(content, "text/html");
            multipart.addBodyPart(htmlPart);

            // PDF attachment part
            if (attachmentPath != null && Files.exists(Paths.get(attachmentPath))) {
                MimeBodyPart attachmentPart = new MimeBodyPart();
                attachmentPart.attachFile(new File(attachmentPath));
                attachmentPart.setFileName("invoice_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".pdf");
                multipart.addBodyPart(attachmentPart);
            }

            message.setContent(multipart);
            mailSender.send(message);
            System.out.println("Invoice email sent successfully to: " + to);

        } catch (Exception e) {
            System.err.println("Error sending email with attachment: " + e.getMessage());
            throw new RuntimeException("Failed to send email with attachment", e);
        }
    }
}