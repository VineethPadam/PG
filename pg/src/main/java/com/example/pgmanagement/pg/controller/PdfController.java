package com.example.pgmanagement.pg.controller;

import com.example.pgmanagement.pg.entity.Payment;
import com.example.pgmanagement.pg.exception.ResourceNotFoundException;
import com.example.pgmanagement.pg.repository.PaymentRepository;
import com.example.pgmanagement.pg.service.PdfService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class PdfController {

    private final PdfService pdfService;
    private final PaymentRepository paymentRepository;

    public PdfController(PdfService pdfService, PaymentRepository paymentRepository) {
        this.pdfService = pdfService;
        this.paymentRepository = paymentRepository;
    }

    @GetMapping("/admin/payments/{id}/invoice-pdf")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<byte[]> downloadInvoiceAdmin(@PathVariable Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));
        
        byte[] pdfBytes = pdfService.generateInvoicePdf(payment);
        return createPdfResponse(pdfBytes, "Invoice-" + payment.getPaymentMonth() + "-" + payment.getPaymentYear() + ".pdf");
    }

    @GetMapping("/admin/payments/{id}/receipt-pdf")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<byte[]> downloadReceiptAdmin(@PathVariable Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));
        
        byte[] pdfBytes = pdfService.generateReceiptPdf(payment);
        return createPdfResponse(pdfBytes, "Receipt-" + payment.getPaymentMonth() + "-" + payment.getPaymentYear() + ".pdf");
    }

    @GetMapping("/customer/payments/{id}/receipt-pdf")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<byte[]> downloadReceiptCustomer(@PathVariable Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));
                
        if (!payment.getCustomer().getUser().getUsername().equals(username)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        byte[] pdfBytes = pdfService.generateReceiptPdf(payment);
        return createPdfResponse(pdfBytes, "Receipt-" + payment.getPaymentMonth() + "-" + payment.getPaymentYear() + ".pdf");
    }

    private ResponseEntity<byte[]> createPdfResponse(byte[] pdfBytes, String filename) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", filename);
        headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");
        return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
    }
}
