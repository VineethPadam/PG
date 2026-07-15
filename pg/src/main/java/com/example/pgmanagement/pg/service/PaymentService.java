package com.example.pgmanagement.pg.service;

import com.example.pgmanagement.pg.dto.PaymentRequestDto;
import com.example.pgmanagement.pg.dto.PaymentResponseDto;
import com.example.pgmanagement.pg.enums.PaymentMethod;
import com.example.pgmanagement.pg.enums.PaymentStatus;
import org.springframework.data.domain.Page;

import java.time.LocalDate;

public interface PaymentService {

    PaymentResponseDto recordPayment(PaymentRequestDto paymentRequestDto);

    PaymentResponseDto updatePaymentStatus(Long paymentId, PaymentStatus status, PaymentMethod method, LocalDate date);

    PaymentResponseDto getPaymentById(Long paymentId);

    Page<PaymentResponseDto> getAllPayments(PaymentStatus status, Long customerId, String search, int page, int size, String sortBy, String sortDir);

    Page<PaymentResponseDto> getPaymentsByCustomerUsername(String username, int page, int size, String sortBy, String sortDir);
}
