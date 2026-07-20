package com.example.pgmanagement.pg.repository;

import com.example.pgmanagement.pg.entity.Customer;
import com.example.pgmanagement.pg.enums.CustomerStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for Customer entities.
 */
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    /**
     * Find customer by the associated user's username.
     */
    Optional<Customer> findByUserUsername(String username);

    /**
     * Check if email already exists in the database.
     */
    boolean existsByEmail(String email);

    /**
     * Find customer by email.
     */
    Optional<Customer> findByEmail(String email);

    /**
     * Dynamic filtering, searching, and pagination of customers.
     * Searches by fullName, email, or phone.
     */
    @Query("SELECT c FROM Customer c WHERE " +
            "(:status IS NULL OR c.status = :status) AND " +
            "(:search IS NULL OR " +
            "LOWER(c.fullName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(c.email) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "c.phone LIKE CONCAT('%', :search, '%'))")
    Page<Customer> findByFilters(
            @Param("status") CustomerStatus status,
            @Param("search") String search,
            Pageable pageable
    );
}
