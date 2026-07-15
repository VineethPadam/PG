package com.example.pgmanagement.pg.controller;

import com.example.pgmanagement.pg.dto.ApiResponse;
import com.example.pgmanagement.pg.dto.CustomerRequestDto;
import com.example.pgmanagement.pg.dto.CustomerResponseDto;
import com.example.pgmanagement.pg.enums.CustomerStatus;
import com.example.pgmanagement.pg.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller for Admin Customer Management.
 * All paths under /api/admin/** require ADMIN role.
 */
@RestController
@RequestMapping("/api/admin/customers")
@PreAuthorize("hasRole('ADMIN')")
public class CustomerController {

    private final CustomerService customerService;

    // Constructor Injection
    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    /**
     * Create a new customer and login user.
     */
    @PostMapping
    public ResponseEntity<ApiResponse<CustomerResponseDto>> createCustomer(
            @Valid @RequestBody CustomerRequestDto customerRequestDto) {
        CustomerResponseDto response = customerService.createCustomer(customerRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Customer created successfully", response));
    }

    /**
     * Update an existing customer.
     */
    @PutMapping("/{customerId}")
    public ResponseEntity<ApiResponse<CustomerResponseDto>> updateCustomer(
            @PathVariable Long customerId,
            @Valid @RequestBody CustomerRequestDto customerRequestDto) {
        CustomerResponseDto response = customerService.updateCustomer(customerId, customerRequestDto);
        return ResponseEntity.ok(
                ApiResponse.success("Customer updated successfully", response)
        );
    }

    /**
     * Get a customer by ID.
     */
    @GetMapping("/{customerId}")
    public ResponseEntity<ApiResponse<CustomerResponseDto>> getCustomerById(
            @PathVariable Long customerId) {
        CustomerResponseDto response = customerService.getCustomerById(customerId);
        return ResponseEntity.ok(
                ApiResponse.success("Customer retrieved successfully", response)
        );
    }

    /**
     * Get list of customers with optional filters, pagination, and sorting.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<CustomerResponseDto>>> getCustomers(
            @RequestParam(required = false) CustomerStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "customerId") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        Page<CustomerResponseDto> responsePage = customerService.getCustomers(
                status, search, page, size, sortBy, sortDir
        );
        return ResponseEntity.ok(
                ApiResponse.success("Customers retrieved successfully", responsePage)
        );
    }

    /**
     * Update customer status (e.g. check out customer).
     */
    @PatchMapping("/{customerId}/status")
    public ResponseEntity<ApiResponse<CustomerResponseDto>> updateCustomerStatus(
            @PathVariable Long customerId,
            @RequestParam CustomerStatus status) {
        CustomerResponseDto response = customerService.updateCustomerStatus(customerId, status);
        return ResponseEntity.ok(
                ApiResponse.success("Customer status updated successfully", response)
        );
    }

    /**
     * Delete a customer profile and associated login user.
     */
    @DeleteMapping("/{customerId}")
    public ResponseEntity<ApiResponse<Void>> deleteCustomer(@PathVariable Long customerId) {
        customerService.deleteCustomer(customerId);
        return ResponseEntity.ok(
                ApiResponse.success("Customer deleted successfully")
        );
    }
}
