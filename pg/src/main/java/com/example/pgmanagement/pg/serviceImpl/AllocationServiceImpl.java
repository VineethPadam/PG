package com.example.pgmanagement.pg.serviceImpl;

import com.example.pgmanagement.pg.dto.AllocationRequestDto;
import com.example.pgmanagement.pg.dto.AllocationResponseDto;
import com.example.pgmanagement.pg.entity.Allocation;
import com.example.pgmanagement.pg.entity.Customer;
import com.example.pgmanagement.pg.entity.Room;
import com.example.pgmanagement.pg.enums.AllocationStatus;
import com.example.pgmanagement.pg.enums.CustomerStatus;
import com.example.pgmanagement.pg.enums.RoomStatus;
import com.example.pgmanagement.pg.exception.DuplicateResourceException;
import com.example.pgmanagement.pg.exception.ResourceNotFoundException;
import com.example.pgmanagement.pg.repository.AllocationRepository;
import com.example.pgmanagement.pg.repository.CustomerRepository;
import com.example.pgmanagement.pg.repository.RoomRepository;
import com.example.pgmanagement.pg.service.AllocationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * Service implementation for Allocation Management.
 */
@Service
public class AllocationServiceImpl implements AllocationService {

    private final AllocationRepository allocationRepository;
    private final CustomerRepository customerRepository;
    private final RoomRepository roomRepository;

    // Constructor Injection
    public AllocationServiceImpl(AllocationRepository allocationRepository,
                                 CustomerRepository customerRepository,
                                 RoomRepository roomRepository) {
        this.allocationRepository = allocationRepository;
        this.customerRepository = customerRepository;
        this.roomRepository = roomRepository;
    }

    @Override
    @Transactional
    public AllocationResponseDto allocateRoom(AllocationRequestDto requestDto) {
        // 1. Fetch customer
        Customer customer = customerRepository.findById(requestDto.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with ID: " + requestDto.getCustomerId()));

        // 2. Fetch room
        Room room = roomRepository.findById(requestDto.getRoomId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Room not found with ID: " + requestDto.getRoomId()));

        // 3. Validate room is available
        if (room.getStatus() != RoomStatus.AVAILABLE) {
            throw new IllegalStateException("Room '" + room.getRoomNumber() + "' is not available for allocation. Current status: " + room.getStatus());
        }

        // 4. Validate customer doesn't already have an active allocation
        if (allocationRepository.existsByCustomerCustomerIdAndAllocationStatus(
                requestDto.getCustomerId(), AllocationStatus.ACTIVE)) {
            throw new DuplicateResourceException(
                    "Customer '" + customer.getFullName() + "' already has an active room allocation");
        }

        // 5. Check room capacity — count active allocations for this room
        long occupiedBeds = allocationRepository.countByRoomRoomIdAndAllocationStatus(
                room.getRoomId(), AllocationStatus.ACTIVE);
        if (occupiedBeds >= room.getTotalBeds()) {
            throw new IllegalStateException(
                    "Room '" + room.getRoomNumber() + "' is fully occupied (" + occupiedBeds + "/" + room.getTotalBeds() + " beds)");
        }

        // 6. Create allocation
        Allocation allocation = new Allocation();
        allocation.setCustomer(customer);
        allocation.setRoom(room);
        allocation.setCheckInDate(requestDto.getCheckInDate());
        allocation.setAgreedRent(requestDto.getAgreedRent());
        allocation.setDepositAmount(requestDto.getDepositAmount());
        allocation.setAllocationStatus(AllocationStatus.ACTIVE);

        Allocation savedAllocation = allocationRepository.save(allocation);

        // 7. Update customer status to ACTIVE
        customer.setStatus(CustomerStatus.ACTIVE);
        customerRepository.save(customer);

        return convertToResponseDto(savedAllocation);
    }

    @Override
    @Transactional
    public AllocationResponseDto checkoutAllocation(Long allocationId) {
        // 1. Fetch allocation
        Allocation allocation = allocationRepository.findById(allocationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Allocation not found with ID: " + allocationId));

        // 2. Validate it is currently active
        if (allocation.getAllocationStatus() != AllocationStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Allocation is not active. Current status: " + allocation.getAllocationStatus());
        }

        // 3. Set checkout date and status
        allocation.setCheckOutDate(LocalDate.now());
        allocation.setAllocationStatus(AllocationStatus.CHECKED_OUT);
        Allocation updatedAllocation = allocationRepository.save(allocation);

        // 4. Update customer status to CHECKED_OUT
        Customer customer = allocation.getCustomer();
        customer.setStatus(CustomerStatus.CHECKED_OUT);
        customerRepository.save(customer);

        return convertToResponseDto(updatedAllocation);
    }

    @Override
    @Transactional(readOnly = true)
    public AllocationResponseDto getAllocationById(Long allocationId) {
        Allocation allocation = allocationRepository.findById(allocationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Allocation not found with ID: " + allocationId));
        return convertToResponseDto(allocation);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AllocationResponseDto> getAllocations(AllocationStatus status,
                                                     Long roomId,
                                                     Long customerId,
                                                     String search,
                                                     int page,
                                                     int size,
                                                     String sortBy,
                                                     String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Allocation> allocationPage = allocationRepository.findByFilters(
                status, roomId, customerId, search, pageable);

        return allocationPage.map(this::convertToResponseDto);
    }

    // ───────────────────────── Helper Methods ─────────────────────────

    private AllocationResponseDto convertToResponseDto(Allocation allocation) {
        AllocationResponseDto dto = new AllocationResponseDto();
        dto.setAllocationId(allocation.getAllocationId());
        dto.setCustomerId(allocation.getCustomer().getCustomerId());
        dto.setCustomerName(allocation.getCustomer().getFullName());
        dto.setRoomId(allocation.getRoom().getRoomId());
        dto.setRoomNumber(allocation.getRoom().getRoomNumber());
        dto.setCheckInDate(allocation.getCheckInDate());
        dto.setCheckOutDate(allocation.getCheckOutDate());
        dto.setAgreedRent(allocation.getAgreedRent());
        dto.setDepositAmount(allocation.getDepositAmount());
        dto.setAllocationStatus(allocation.getAllocationStatus());
        return dto;
    }
}
