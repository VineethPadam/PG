package com.example.pgmanagement.pg.controller;

import com.example.pgmanagement.pg.dto.ApiResponse;
import com.example.pgmanagement.pg.dto.CustomerProfileEditDto;
import com.example.pgmanagement.pg.dto.CustomerProfileResponseDto;
import com.example.pgmanagement.pg.dto.CustomerResponseDto;
import com.example.pgmanagement.pg.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes the logged-in customer's own profile and active allocation details.
 */
@RestController
@RequestMapping("/api/customer/profile")
@PreAuthorize("hasRole('CUSTOMER')")
public class CustomerProfileController {

    private final CustomerService customerService;

    public CustomerProfileController(CustomerService customerService) {
        this.customerService = customerService;
    }

    /**
     * Returns the logged-in customer's profile information
     * and their active room allocation details (if any).
     */
    @GetMapping
    public ResponseEntity<ApiResponse<CustomerProfileResponseDto>> getMyProfile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        CustomerProfileResponseDto profile = customerService.getCustomerProfile(username);
        return ResponseEntity.ok(ApiResponse.success("Profile retrieved successfully", profile));
    }

    /**
     * Update the logged-in customer's profile (limited fields).
     */
    @PutMapping
    public ResponseEntity<ApiResponse<CustomerResponseDto>> updateMyProfile(
            @Valid @RequestBody CustomerProfileEditDto dto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        CustomerResponseDto response = customerService.updateOwnProfile(username, dto);
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", response));
    }
}
