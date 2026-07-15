package com.example.pgmanagement.pg.controller;

import com.example.pgmanagement.pg.dto.ApiResponse;
import com.example.pgmanagement.pg.dto.ComplaintResolveDto;
import com.example.pgmanagement.pg.dto.ComplaintResponseDto;
import com.example.pgmanagement.pg.enums.ComplaintStatus;
import com.example.pgmanagement.pg.service.ComplaintService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/complaints")
@PreAuthorize("hasRole('ADMIN')")
public class AdminComplaintController {

    private final ComplaintService complaintService;

    public AdminComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    /**
     * Get all complaints with filters, pagination and sorting.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<ComplaintResponseDto>>> getAllComplaints(
            @RequestParam(required = false) ComplaintStatus status,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "complaintId") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        Page<ComplaintResponseDto> responsePage = complaintService.getAllComplaints(
                status, category, search, page, size, sortBy, sortDir
        );
        return ResponseEntity.ok(ApiResponse.success("Complaints retrieved successfully", responsePage));
    }

    /**
     * Resolve a complaint with notes.
     */
    @PutMapping("/{complaintId}/resolve")
    public ResponseEntity<ApiResponse<ComplaintResponseDto>> resolveComplaint(
            @PathVariable Long complaintId,
            @Valid @RequestBody ComplaintResolveDto resolveDto) {
        ComplaintResponseDto response = complaintService.resolveComplaint(complaintId, resolveDto);
        return ResponseEntity.ok(ApiResponse.success("Complaint resolved successfully", response));
    }

    /**
     * Update status of a complaint (e.g. IN_PROGRESS).
     */
    @PatchMapping("/{complaintId}/status")
    public ResponseEntity<ApiResponse<ComplaintResponseDto>> updateComplaintStatus(
            @PathVariable Long complaintId,
            @RequestParam ComplaintStatus status) {
        ComplaintResponseDto response = complaintService.updateComplaintStatus(complaintId, status);
        return ResponseEntity.ok(ApiResponse.success("Complaint status updated successfully", response));
    }

    /**
     * Get complaint details by ID.
     */
    @GetMapping("/{complaintId}")
    public ResponseEntity<ApiResponse<ComplaintResponseDto>> getComplaintById(@PathVariable Long complaintId) {
        ComplaintResponseDto response = complaintService.getComplaintById(complaintId);
        return ResponseEntity.ok(ApiResponse.success("Complaint retrieved successfully", response));
    }
}
