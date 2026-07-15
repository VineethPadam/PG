package com.example.pgmanagement.pg.controller;

import com.example.pgmanagement.pg.dto.ApiResponse;
import com.example.pgmanagement.pg.dto.ComplaintRequestDto;
import com.example.pgmanagement.pg.dto.ComplaintResponseDto;
import com.example.pgmanagement.pg.service.ComplaintService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customer/complaints")
@PreAuthorize("hasRole('CUSTOMER')")
public class CustomerComplaintController {

    private final ComplaintService complaintService;

    public CustomerComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    /**
     * Lodge a new complaint.
     */
    @PostMapping
    public ResponseEntity<ApiResponse<ComplaintResponseDto>> lodgeComplaint(
            @Valid @RequestBody ComplaintRequestDto requestDto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        ComplaintResponseDto response = complaintService.lodgeComplaint(username, requestDto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Complaint lodged successfully", response));
    }

    /**
     * View complaints submitted by the logged-in customer.
     */
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<Page<ComplaintResponseDto>>> getMyComplaints(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "complaintId") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        Page<ComplaintResponseDto> responsePage = complaintService.getCustomerComplaints(
                username, page, size, sortBy, sortDir
        );
        return ResponseEntity.ok(ApiResponse.success("Your complaints retrieved successfully", responsePage));
    }
}
