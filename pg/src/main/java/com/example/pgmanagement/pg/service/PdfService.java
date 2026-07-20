package com.example.pgmanagement.pg.service;

import com.example.pgmanagement.pg.entity.Payment;

public interface PdfService {
    byte[] generateInvoicePdf(Payment payment);
    byte[] generateReceiptPdf(Payment payment);
}
