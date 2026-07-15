package com.example.pgmanagement.pg.dto;

import com.example.pgmanagement.pg.enums.CustomerStatus;

import java.time.LocalDate;

/**
 * DTO for sending Customer details in API responses.
 * Includes nested user account information.
 */
public class CustomerResponseDto {

    private Long customerId;
    private String fullName;
    private String phone;
    private String email;
    private String address;
    private LocalDate joinDate;
    private CustomerStatus status;
    private Long userId;
    private String username;

    // ───────────────────────── Constructors ─────────────────────────

    public CustomerResponseDto() {
    }

    public CustomerResponseDto(Long customerId, String fullName, String phone, String email, String address, LocalDate joinDate, CustomerStatus status, Long userId, String username) {
        this.customerId = customerId;
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.joinDate = joinDate;
        this.status = status;
        this.userId = userId;
        this.username = username;
    }

    // ───────────────────────── Getters & Setters ─────────────────────────

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public LocalDate getJoinDate() {
        return joinDate;
    }

    public void setJoinDate(LocalDate joinDate) {
        this.joinDate = joinDate;
    }

    public CustomerStatus getStatus() {
        return status;
    }

    public void setStatus(CustomerStatus status) {
        this.status = status;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    // ───────────────────────── toString ─────────────────────────

    @Override
    public String toString() {
        return "CustomerResponseDto{" +
                "customerId=" + customerId +
                ", fullName='" + fullName + '\'' +
                ", phone='" + phone + '\'' +
                ", email='" + email + '\'' +
                ", address='" + address + '\'' +
                ", joinDate=" + joinDate +
                ", status=" + status +
                ", userId=" + userId +
                ", username='" + username + '\'' +
                '}';
    }
}
