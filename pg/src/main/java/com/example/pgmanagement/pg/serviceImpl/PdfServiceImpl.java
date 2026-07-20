package com.example.pgmanagement.pg.serviceImpl;

import com.example.pgmanagement.pg.entity.Allocation;
import com.example.pgmanagement.pg.entity.Customer;
import com.example.pgmanagement.pg.entity.Payment;
import com.example.pgmanagement.pg.enums.AllocationStatus;
import com.example.pgmanagement.pg.repository.AllocationRepository;
import com.example.pgmanagement.pg.service.PdfService;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

@Service
public class PdfServiceImpl implements PdfService {

    private final TemplateEngine templateEngine;
    private final AllocationRepository allocationRepository;

    public PdfServiceImpl(TemplateEngine templateEngine, AllocationRepository allocationRepository) {
        this.templateEngine = templateEngine;
        this.allocationRepository = allocationRepository;
    }

    @Override
    public byte[] generateInvoicePdf(Payment payment) {
        Context context = prepareContext(payment, "INVOICE");
        String html = templateEngine.process("pdf-invoice", context);
        return generatePdfFromHtml(html);
    }

    @Override
    public byte[] generateReceiptPdf(Payment payment) {
        Context context = prepareContext(payment, "RECEIPT");
        String html = templateEngine.process("pdf-receipt", context);
        return generatePdfFromHtml(html);
    }

    private Context prepareContext(Payment payment, String documentType) {
        Context context = new Context();
        Customer customer = payment.getCustomer();
        
        Optional<Allocation> activeAllocation = allocationRepository
                .findByCustomerCustomerIdAndAllocationStatus(customer.getCustomerId(), AllocationStatus.ACTIVE);
                
        String roomNumber = activeAllocation.map(a -> a.getRoom().getRoomNumber()).orElse("N/A");

        context.setVariable("documentType", documentType);
        context.setVariable("invoiceNumber", "INV-" + payment.getPaymentYear() + "-" + payment.getPaymentId());
        context.setVariable("date", LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy")));
        
        context.setVariable("customerName", customer.getFullName());
        context.setVariable("customerPhone", customer.getPhone());
        context.setVariable("customerEmail", customer.getEmail());
        context.setVariable("roomNumber", roomNumber);
        
        context.setVariable("paymentMonth", payment.getPaymentMonth());
        context.setVariable("paymentYear", payment.getPaymentYear());
        context.setVariable("amount", payment.getAmount());
        context.setVariable("status", payment.getPaymentStatus().name());
        
        if (payment.getPaymentDate() != null) {
            context.setVariable("paymentDate", payment.getPaymentDate().format(DateTimeFormatter.ofPattern("dd MMM yyyy")));
        }
        if (payment.getPaymentMethod() != null) {
            context.setVariable("paymentMethod", payment.getPaymentMethod().name());
        }

        return context;
    }

    private byte[] generatePdfFromHtml(String html) {
        try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.withHtmlContent(html, null);
            builder.toStream(os);
            builder.run();
            return os.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error generating PDF", e);
        }
    }
}
