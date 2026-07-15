package com.example.pgmanagement.pg.repository;

import com.example.pgmanagement.pg.entity.Complaint;
import com.example.pgmanagement.pg.enums.ComplaintStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    /**
     * Find complaints by customer ID (paginated).
     */
    Page<Complaint> findByCustomerCustomerId(Long customerId, Pageable pageable);

    /**
     * Dynamic filtering, searching, and pagination of complaints.
     */
    @Query("SELECT c FROM Complaint c WHERE " +
            "(:status IS NULL OR c.status = :status) AND " +
            "(:category IS NULL OR LOWER(c.category) = LOWER(:category)) AND " +
            "(:customerId IS NULL OR c.customer.customerId = :customerId) AND " +
            "(:search IS NULL OR LOWER(c.description) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(c.customer.fullName) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Complaint> findByFilters(
            @Param("status") ComplaintStatus status,
            @Param("category") String category,
            @Param("customerId") Long customerId,
            @Param("search") String search,
            Pageable pageable
    );
}
