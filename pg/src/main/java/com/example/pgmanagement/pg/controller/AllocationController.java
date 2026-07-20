package com.example.pgmanagement.pg.controller;

import com.example.pgmanagement.pg.dto.AllocationRequestDto;
import com.example.pgmanagement.pg.dto.AllocationResponseDto;
import com.example.pgmanagement.pg.dto.ApiResponse;
import com.example.pgmanagement.pg.dto.RoomResponseDto;
import com.example.pgmanagement.pg.enums.AllocationStatus;
import com.example.pgmanagement.pg.service.AllocationService;
import com.example.pgmanagement.pg.service.RoundRobinService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller for Admin Allocation Management.
 */
@RestController
@RequestMapping("/api/admin/allocations")
@PreAuthorize("hasRole('ADMIN')")
public class AllocationController {

    private final AllocationService allocationService;
    private final RoundRobinService roundRobinService;

    public AllocationController(AllocationService allocationService, RoundRobinService roundRobinService) {
        this.allocationService = allocationService;
        this.roundRobinService = roundRobinService;
    }

    /**
     * Allocate a room to a customer.
     */
    @PostMapping
    public ResponseEntity<ApiResponse<AllocationResponseDto>> allocateRoom(
            @Valid @RequestBody AllocationRequestDto requestDto) {
        AllocationResponseDto response = allocationService.allocateRoom(requestDto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Room allocated successfully", response));
    }

    /**
     * Checkout a customer from their allocation.
     */
    @PatchMapping("/{allocationId}/checkout")
    public ResponseEntity<ApiResponse<AllocationResponseDto>> checkoutAllocation(
            @PathVariable Long allocationId) {
        AllocationResponseDto response = allocationService.checkoutAllocation(allocationId);
        return ResponseEntity.ok(
                ApiResponse.success("Customer checked out successfully", response)
        );
    }

    /**
     * Get allocation by ID.
     */
    @GetMapping("/{allocationId}")
    public ResponseEntity<ApiResponse<AllocationResponseDto>> getAllocationById(
            @PathVariable Long allocationId) {
        AllocationResponseDto response = allocationService.getAllocationById(allocationId);
        return ResponseEntity.ok(
                ApiResponse.success("Allocation retrieved successfully", response)
        );
    }

    /**
     * Get all allocations with filters, pagination, and sorting.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<AllocationResponseDto>>> getAllocations(
            @RequestParam(required = false) AllocationStatus status,
            @RequestParam(required = false) Long roomId,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "allocationId") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Page<AllocationResponseDto> responsePage = allocationService.getAllocations(
                status, roomId, customerId, search, page, size, sortBy, sortDir
        );
        return ResponseEntity.ok(
                ApiResponse.success("Allocations retrieved successfully", responsePage)
        );
    }

    /**
     * Suggest next available room using round-robin.
     */
    @GetMapping("/suggest-room")
    public ResponseEntity<ApiResponse<RoomResponseDto>> suggestNextRoom() {
        RoomResponseDto suggestedRoom = roundRobinService.suggestNextRoom();
        if (suggestedRoom == null) {
            return ResponseEntity.ok(
                    ApiResponse.success("No rooms available for allocation", null)
            );
        }
        return ResponseEntity.ok(
                ApiResponse.success("Next room suggested successfully", suggestedRoom)
        );
    }
}
