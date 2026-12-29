package com.tribe.onecolive.controller.invoice;

import com.tribe.onecolive.model.invoice.Invoice;
import com.tribe.onecolive.model.tenant.response.TenantDetails;
import com.tribe.onecolive.service.InvoiceService;
import com.tribe.onecolive.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    @Autowired
    private InvoiceService invoiceService;

    @Autowired
    private com.tribe.onecolive.controller.rent.RentRepository rentRepository;

    @Autowired
    private EmailService emailService;

    @GetMapping("/{id}")
    public ResponseEntity<Invoice> getInvoiceById(@PathVariable Long id) {
        Optional<Invoice> invoice = invoiceService.findById(id);
        return invoice.map(value -> ResponseEntity.ok().body(value))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/number/{invoiceNumber}")
    public ResponseEntity<Invoice> getInvoiceByNumber(@PathVariable String invoiceNumber) {
        Optional<Invoice> invoice = invoiceService.findByInvoiceNumber(invoiceNumber);
        return invoice.map(value -> ResponseEntity.ok().body(value))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/tenant/{tenantId}")
    public ResponseEntity<List<Invoice>> getInvoicesByTenant(@PathVariable Long tenantId) {
        List<Invoice> invoices = invoiceService.findByTenantId(tenantId);
        return ResponseEntity.ok(invoices);
    }

    @GetMapping("/rent/{rentId}")
    public ResponseEntity<List<Invoice>> getInvoicesByRent(@PathVariable Long rentId) {
        List<Invoice> invoices = invoiceService.findByRentId(rentId);
        return ResponseEntity.ok(invoices);
    }

    @GetMapping("/download/{fileName}")
    public ResponseEntity<ByteArrayResource> downloadInvoice(@PathVariable String fileName) {
        try {
            byte[] pdfData = invoiceService.getInvoicePDF(fileName);
            ByteArrayResource resource = new ByteArrayResource(pdfData);

            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName);
            headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_PDF_VALUE);

            return ResponseEntity.ok()
                    .headers(headers)
                    .contentLength(pdfData.length)
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(resource);

        } catch (IOException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/view/{fileName}")
    public ResponseEntity<ByteArrayResource> viewInvoice(@PathVariable String fileName) {
        try {
            byte[] pdfData = invoiceService.getInvoicePDF(fileName);
            ByteArrayResource resource = new ByteArrayResource(pdfData);

            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_PDF_VALUE);

            return ResponseEntity.ok()
                    .headers(headers)
                    .contentLength(pdfData.length)
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(resource);

        } catch (IOException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/generate/{rentId}")
    public ResponseEntity<?> generateInvoiceForRent(@PathVariable Long rentId) {
        try {
            Optional<com.tribe.onecolive.controller.rent.Rent> rentOpt =
                    rentRepository.findById(rentId);
            if (rentOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Rent record not found with id: " + rentId);
            }
            com.tribe.onecolive.controller.rent.Rent rent = rentOpt.get();
            List<Invoice> existing = invoiceService.findByRentId(rentId);
            Invoice invoice =
                    existing.isEmpty()
                            ? invoiceService.createInvoice(rent, rent.getTenant())
                            : existing.get(0);
            if (invoice.getPdfUrl() == null || invoice.getPdfUrl().isBlank()) {
                invoiceService.generatePDFInvoice(invoice);
            }
            return ResponseEntity.ok(invoice);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error generating invoice: " + e.getMessage());
        }
    }

    @PostMapping("/send-email/{invoiceId}")
    public ResponseEntity<String> sendInvoiceEmail(@PathVariable Long invoiceId, 
                                                   @RequestParam String tenantEmail,
                                                   @RequestParam(required = false) String ownerEmail) {
        try {
            Optional<Invoice> invoice = invoiceService.findById(invoiceId);
            if (invoice.isPresent()) {
                Invoice inv = invoice.get();
                
                // Ensure PDF is generated if not already available
                if (inv.getPdfUrl() == null || inv.getPdfFilePath() == null) {
                    invoiceService.generatePDFInvoice(inv);
                }
                
                // Send email with both PDF attachment and download link
                invoiceService.sendInvoiceEmailWithAttachmentAndLink(inv, tenantEmail, ownerEmail);
                
                return ResponseEntity.ok("Invoice email sent successfully with PDF attachment and download link to: " + tenantEmail + 
                    (ownerEmail != null ? " and " + ownerEmail : "") + 
                    ". Download link: " + inv.getPdfUrl());
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error sending invoice email: " + e.getMessage());
        }
    }

    @PostMapping("/test-email")
    public ResponseEntity<String> testInvoiceEmail(@RequestParam String tenantEmail,
                                                   @RequestParam(required = false) String ownerEmail) {
        try {
            // Use InvoiceService method to send test email with mock data
            String result = invoiceService.sendTestInvoiceEmail(tenantEmail, ownerEmail);
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error sending test invoice email: " + e.getMessage());
        }
    }
}