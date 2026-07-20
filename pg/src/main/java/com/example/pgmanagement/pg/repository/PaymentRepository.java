package com.example.pgmanagement.pg.repository;

import com.example.pgmanagement.pg.entity.Payment;
import com.example.pgmanagement.pg.enums.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    /**
     * Find payments by customer ID (paginated).
     */
    Page<Payment> findByCustomerCustomerId(Long customerId, Pageable pageable);

    /**
     * Find the first payment for a specific customer, month and year to prevent duplicate rent bills without NonUniqueResultException.
     */
    Optional<Payment> findFirstByCustomerCustomerIdAndPaymentMonthAndPaymentYear(Long customerId, String paymentMonth, Integer paymentYear);

    /**
     * Dynamic filtering, searching, and pagination of payments.
     */
    @Query("SELECT p FROM Payment p WHERE " +
            "(:status IS NULL OR p.paymentStatus = :status) AND " +
            "(:customerId IS NULL OR p.customer.customerId = :customerId) AND " +
            "(:search IS NULL OR LOWER(p.customer.fullName) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Payment> findByFilters(
            @Param("status") PaymentStatus status,
            @Param("customerId") Long customerId,
            @Param("search") String search,
            Pageable pageable
    );
}
