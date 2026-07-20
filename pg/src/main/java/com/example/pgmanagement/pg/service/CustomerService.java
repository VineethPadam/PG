package com.example.pgmanagement.pg.service;

import com.example.pgmanagement.pg.dto.CustomerProfileEditDto;
import com.example.pgmanagement.pg.dto.CustomerProfileResponseDto;
import com.example.pgmanagement.pg.dto.CustomerRequestDto;
import com.example.pgmanagement.pg.dto.CustomerResponseDto;
import com.example.pgmanagement.pg.enums.CustomerStatus;
import org.springframework.data.domain.Page;

/**
 * Service interface for Customer Management operations.
 */
public interface CustomerService {

    /**
     * Create a new Customer profile and corresponding login account.
     */
    CustomerResponseDto createCustomer(CustomerRequestDto customerRequestDto);

    /**
     * Update an existing Customer profile and user credentials.
     */
    CustomerResponseDto updateCustomer(Long customerId, CustomerRequestDto customerRequestDto);

    /**
     * Get Customer details by ID.
     */
    CustomerResponseDto getCustomerById(Long customerId);

    /**
     * Retrieve paginated, sorted, and filtered list of Customers.
     */
    Page<CustomerResponseDto> getCustomers(CustomerStatus status,
                                           String search,
                                           int page,
                                           int size,
                                           String sortBy,
                                           String sortDir);

    /**
     * Update only the status of a Customer (e.g. check out).
     */
    CustomerResponseDto updateCustomerStatus(Long customerId, CustomerStatus status);

    /**
     * Delete a Customer profile and their login account.
     */
    void deleteCustomer(Long customerId);

    /**
     * Get Customer profile details by user login username.
     */
    CustomerProfileResponseDto getCustomerProfile(String username);

    /**
     * Update user profile by login username.
     */
    CustomerResponseDto updateOwnProfile(String username, CustomerProfileEditDto profileEditDto);

    /**
     * Send a 6-digit OTP code to the customer's email.
     */
    void sendForgotPasswordOtp(String email, String appUrl);

    /**
     * Verify the OTP and reset the user's password.
     */
    void resetPasswordWithOtp(String email, String otp, String newPassword);
}
