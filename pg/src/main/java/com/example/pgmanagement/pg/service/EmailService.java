package com.example.pgmanagement.pg.service;

import com.example.pgmanagement.pg.entity.Payment;

public interface EmailService {
    void sendInvoiceEmail(Payment payment);
    void sendPaymentReceiptEmail(Payment payment, byte[] pdfBytes);
    void sendOtpEmail(String email, String customerName, String otp, String resetLink);
}
