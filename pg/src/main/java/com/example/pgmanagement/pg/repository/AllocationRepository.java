package com.example.pgmanagement.pg.repository;

import com.example.pgmanagement.pg.entity.Allocation;
import com.example.pgmanagement.pg.enums.AllocationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for Allocation entities.
 */
@Repository
public interface AllocationRepository extends JpaRepository<Allocation, Long> {

    /**
     * Counts active allocations for a specific room.
     */
    long countByRoomRoomIdAndAllocationStatus(Long roomId, AllocationStatus status);

    /**
     * Checks if a customer already has an active allocation.
     */
    boolean existsByCustomerCustomerIdAndAllocationStatus(Long customerId, AllocationStatus status);

    /**
     * Finds the active allocation for a customer.
     */
    Optional<Allocation> findByCustomerCustomerIdAndAllocationStatus(Long customerId, AllocationStatus status);

    /**
     * Finds all allocations for a customer (any status) for cascading deletes.
     */
    Page<Allocation> findByCustomerCustomerId(Long customerId, Pageable pageable);

    /**
     * Dynamic filtering, searching, and pagination of allocations.
     */
    @Query("SELECT a FROM Allocation a WHERE " +
            "(:status IS NULL OR a.allocationStatus = :status) AND " +
            "(:roomId IS NULL OR a.room.roomId = :roomId) AND " +
            "(:customerId IS NULL OR a.customer.customerId = :customerId) AND " +
            "(:search IS NULL OR LOWER(a.customer.fullName) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Allocation> findByFilters(
            @Param("status") AllocationStatus status,
            @Param("roomId") Long roomId,
            @Param("customerId") Long customerId,
            @Param("search") String search,
            Pageable pageable
    );
}
