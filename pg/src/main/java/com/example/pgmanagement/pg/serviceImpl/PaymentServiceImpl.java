package com.example.pgmanagement.pg.serviceImpl;

import com.example.pgmanagement.pg.dto.PaymentRequestDto;
import com.example.pgmanagement.pg.dto.PaymentResponseDto;
import com.example.pgmanagement.pg.entity.Customer;
import com.example.pgmanagement.pg.entity.Payment;
import com.example.pgmanagement.pg.enums.PaymentMethod;
import com.example.pgmanagement.pg.enums.PaymentStatus;
import com.example.pgmanagement.pg.exception.DuplicateResourceException;
import com.example.pgmanagement.pg.exception.ResourceNotFoundException;
import com.example.pgmanagement.pg.repository.CustomerRepository;
import com.example.pgmanagement.pg.repository.PaymentRepository;
import com.example.pgmanagement.pg.service.EmailService;
import com.example.pgmanagement.pg.service.PaymentService;
import com.example.pgmanagement.pg.service.PdfService;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final CustomerRepository customerRepository;
    private final ModelMapper modelMapper;
    private final EmailService emailService;
    private final PdfService pdfService;

    public PaymentServiceImpl(PaymentRepository paymentRepository,
                              CustomerRepository customerRepository,
                              ModelMapper modelMapper,
                              EmailService emailService,
                              PdfService pdfService) {
        this.paymentRepository = paymentRepository;
        this.customerRepository = customerRepository;
        this.modelMapper = modelMapper;
        this.emailService = emailService;
        this.pdfService = pdfService;
    }

    @Override
    @Transactional
    public PaymentResponseDto recordPayment(PaymentRequestDto paymentRequestDto) {
        Customer customer = customerRepository.findById(paymentRequestDto.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + paymentRequestDto.getCustomerId()));

        // Check if a record already exists for the same month & year to avoid double billing
        paymentRepository.findFirstByCustomerCustomerIdAndPaymentMonthAndPaymentYear(
                paymentRequestDto.getCustomerId(),
                paymentRequestDto.getPaymentMonth(),
                paymentRequestDto.getPaymentYear()
        ).ifPresent(p -> {
            throw new DuplicateResourceException("Payment record already exists for " + 
                    paymentRequestDto.getPaymentMonth() + " " + paymentRequestDto.getPaymentYear());
        });

        Payment payment = new Payment();
        payment.setCustomer(customer);
        payment.setPaymentMonth(paymentRequestDto.getPaymentMonth());
        payment.setPaymentYear(paymentRequestDto.getPaymentYear());
        payment.setAmount(paymentRequestDto.getAmount());
        payment.setPaymentDate(paymentRequestDto.getPaymentDate());
        payment.setPaymentMethod(paymentRequestDto.getPaymentMethod());
        payment.setPaymentStatus(paymentRequestDto.getPaymentStatus());

        Payment savedPayment = paymentRepository.save(payment);
        
        try {
            if (savedPayment.getPaymentStatus() == PaymentStatus.PAID) {
                byte[] pdfBytes = pdfService.generateReceiptPdf(savedPayment);
                emailService.sendPaymentReceiptEmail(savedPayment, pdfBytes);
            } else {
                emailService.sendInvoiceEmail(savedPayment);
            }
        } catch (Exception e) {
            // Log error, don't block payment creation
            System.err.println("Failed to send email: " + e.getMessage());
        }
        
        return convertToResponseDto(savedPayment);
    }

    @Override
    @Transactional
    public PaymentResponseDto updatePaymentStatus(Long paymentId, PaymentStatus status, PaymentMethod method, LocalDate date) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment record not found with ID: " + paymentId));

        payment.setPaymentStatus(status);
        if (status == PaymentStatus.PAID) {
            payment.setPaymentMethod(method != null ? method : PaymentMethod.CASH);
            payment.setPaymentDate(date != null ? date : LocalDate.now());
        } else {
            payment.setPaymentMethod(null);
            payment.setPaymentDate(null);
        }

        Payment updatedPayment = paymentRepository.save(payment);
        
        if (status == PaymentStatus.PAID) {
            try {
                byte[] pdfBytes = pdfService.generateReceiptPdf(updatedPayment);
                emailService.sendPaymentReceiptEmail(updatedPayment, pdfBytes);
            } catch (Exception e) {
                // Log error
                System.err.println("Failed to send receipt email: " + e.getMessage());
            }
        }
        
        return convertToResponseDto(updatedPayment);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponseDto getPaymentById(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment record not found with ID: " + paymentId));
        return convertToResponseDto(payment);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PaymentResponseDto> getAllPayments(PaymentStatus status, Long customerId, String search, int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Payment> paymentPage = paymentRepository.findByFilters(status, customerId, search, pageable);
        return paymentPage.map(this::convertToResponseDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PaymentResponseDto> getPaymentsByCustomerUsername(String username, int page, int size, String sortBy, String sortDir) {
        Customer customer = customerRepository.findByUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found for user: " + username));

        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Payment> paymentPage = paymentRepository.findByCustomerCustomerId(customer.getCustomerId(), pageable);
        return paymentPage.map(this::convertToResponseDto);
    }

    private PaymentResponseDto convertToResponseDto(Payment payment) {
        PaymentResponseDto dto = modelMapper.map(payment, PaymentResponseDto.class);
        if (payment.getCustomer() != null) {
            dto.setCustomerId(payment.getCustomer().getCustomerId());
            dto.setCustomerName(payment.getCustomer().getFullName());
        }
        return dto;
    }
}
