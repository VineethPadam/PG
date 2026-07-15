package com.example.pgmanagement.pg.service;

import com.example.pgmanagement.pg.dto.AllocationRequestDto;
import com.example.pgmanagement.pg.dto.AllocationResponseDto;
import com.example.pgmanagement.pg.enums.AllocationStatus;
import org.springframework.data.domain.Page;

/**
 * Service interface for Allocation Management operations.
 */
public interface AllocationService {

    /**
     * Allocate a room to a customer.
     */
    AllocationResponseDto allocateRoom(AllocationRequestDto requestDto);

    /**
     * Check out a customer from their current allocation.
     */
    AllocationResponseDto checkoutAllocation(Long allocationId);

    /**
     * Get allocation details by ID.
     */
    AllocationResponseDto getAllocationById(Long allocationId);

    /**
     * Retrieve paginated, sorted, and filtered list of allocations.
     */
    Page<AllocationResponseDto> getAllocations(AllocationStatus status,
                                              Long roomId,
                                              Long customerId,
                                              String search,
                                              int page,
                                              int size,
                                              String sortBy,
                                              String sortDir);
}
