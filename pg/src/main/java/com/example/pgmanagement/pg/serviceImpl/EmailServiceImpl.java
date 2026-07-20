package com.example.pgmanagement.pg.serviceImpl;

import com.example.pgmanagement.pg.entity.Payment;
import com.example.pgmanagement.pg.service.EmailService;
import jakarta.mail.internet.MimeMessage;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Service
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    public EmailServiceImpl(JavaMailSender mailSender, TemplateEngine templateEngine) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
    }

    @Override
    public void sendInvoiceEmail(Payment payment) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom("mitsonlineassessmentportal@gmail.com", "StayEase PG");
            helper.setTo(payment.getCustomer().getEmail());
            helper.setSubject("StayEase - Rent Invoice for " + payment.getPaymentMonth() + " " + payment.getPaymentYear());

            Context context = new Context();
            context.setVariable("customerName", payment.getCustomer().getFullName());
            context.setVariable("paymentMonth", payment.getPaymentMonth());
            context.setVariable("paymentYear", payment.getPaymentYear());
            context.setVariable("amount", payment.getAmount());
            context.setVariable("invoiceNumber", "INV-" + payment.getPaymentYear() + "-" + payment.getPaymentId());
            context.setVariable("dueDate", "Last day of " + payment.getPaymentMonth());

            String htmlContent = templateEngine.process("email-invoice", context);
            helper.setText(htmlContent, true);

            mailSender.send(message);
        } catch (Exception e) {
            // Log error but don't fail the entire bill-generation operation
            System.err.println("[EmailService] Failed to send invoice email to " + payment.getCustomer().getEmail() + ": " + e.getMessage());
        }
    }

    @Override
    public void sendPaymentReceiptEmail(Payment payment, byte[] pdfBytes) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom("mitsonlineassessmentportal@gmail.com", "StayEase PG");
            helper.setTo(payment.getCustomer().getEmail());
            helper.setSubject("StayEase - Payment Receipt for " + payment.getPaymentMonth() + " " + payment.getPaymentYear());

            Context context = new Context();
            context.setVariable("customerName", payment.getCustomer().getFullName());
            context.setVariable("paymentMonth", payment.getPaymentMonth());
            context.setVariable("paymentYear", payment.getPaymentYear());
            context.setVariable("amount", payment.getAmount());
            context.setVariable("receiptNumber", "RCT-" + payment.getPaymentYear() + "-" + payment.getPaymentId());
            context.setVariable("paymentDate", payment.getPaymentDate());
            context.setVariable("paymentMethod", payment.getPaymentMethod());

            String htmlContent = templateEngine.process("email-receipt", context);
            helper.setText(htmlContent, true);

            String filename = "Receipt-" + payment.getPaymentMonth() + "-" + payment.getPaymentYear() + ".pdf";
            helper.addAttachment(filename, new ByteArrayResource(pdfBytes));

            mailSender.send(message);
        } catch (Exception e) {
            // Log error but don't fail the payment-confirmation operation
            System.err.println("[EmailService] Failed to send receipt email to " + payment.getCustomer().getEmail() + ": " + e.getMessage());
        }
    }

    @Override
    public void sendOtpEmail(String email, String customerName, String otp, String resetLink) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom("mitsonlineassessmentportal@gmail.com", "StayEase PG");
            helper.setTo(email);
            helper.setSubject("StayEase - Password Reset Request");

            Context context = new Context();
            context.setVariable("customerName", customerName);
            context.setVariable("otp", otp);
            context.setVariable("resetLink", resetLink);

            String htmlContent = templateEngine.process("email-otp", context);
            helper.setText(htmlContent, true);

            mailSender.send(message);
        } catch (Exception e) {
            System.err.println("[EmailService] Failed to send OTP email to " + email + ": " + e.getMessage());
            throw new RuntimeException("Failed to send OTP email: " + e.getMessage());
        }
    }
}
