package com.example.pgmanagement.pg.controller;

import com.example.pgmanagement.pg.dto.ApiResponse;
import com.example.pgmanagement.pg.dto.PaymentRequestDto;
import com.example.pgmanagement.pg.dto.PaymentResponseDto;
import com.example.pgmanagement.pg.enums.PaymentMethod;
import com.example.pgmanagement.pg.enums.PaymentStatus;
import com.example.pgmanagement.pg.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/admin/payments")
@PreAuthorize("hasRole('ADMIN')")
public class AdminPaymentController {

    private final PaymentService paymentService;

    public AdminPaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    /**
     * Record a new payment due for a customer.
     */
    @PostMapping
    public ResponseEntity<ApiResponse<PaymentResponseDto>> recordPayment(
            @Valid @RequestBody PaymentRequestDto requestDto) {
        PaymentResponseDto response = paymentService.recordPayment(requestDto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Payment record created successfully", response));
    }

    /**
     * Manually update the payment status (e.g. mark it paid, overdue, etc.).
     */
    @PutMapping("/{paymentId}/status")
    public ResponseEntity<ApiResponse<PaymentResponseDto>> updatePaymentStatus(
            @PathVariable Long paymentId,
            @RequestParam PaymentStatus status,
            @RequestParam(required = false) PaymentMethod method,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        PaymentResponseDto response = paymentService.updatePaymentStatus(paymentId, status, method, date);
        return ResponseEntity.ok(ApiResponse.success("Payment status updated successfully", response));
    }

    /**
     * Retrieve payment record by ID.
     */
    @GetMapping("/{paymentId}")
    public ResponseEntity<ApiResponse<PaymentResponseDto>> getPaymentById(@PathVariable Long paymentId) {
        PaymentResponseDto response = paymentService.getPaymentById(paymentId);
        return ResponseEntity.ok(ApiResponse.success("Payment retrieved successfully", response));
    }

    /**
     * Get all payments with filters, pagination and sorting.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<PaymentResponseDto>>> getAllPayments(
            @RequestParam(required = false) PaymentStatus status,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "paymentId") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        Page<PaymentResponseDto> responsePage = paymentService.getAllPayments(
                status, customerId, search, page, size, sortBy, sortDir
        );
        return ResponseEntity.ok(ApiResponse.success("Payments retrieved successfully", responsePage));
    }
}
