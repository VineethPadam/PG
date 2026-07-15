package com.example.pgmanagement.pg.dto;

import com.example.pgmanagement.pg.enums.CustomerStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * DTO for creating or updating a Customer.
 * Contains both Customer profile info and User account credentials.
 */
public class CustomerRequestDto {

    @NotBlank(message = "Full name is required")
    @Size(max = 100, message = "Full name cannot exceed 100 characters")
    private String fullName;

    @NotBlank(message = "Phone number is required")
    @Size(max = 15, message = "Phone number cannot exceed 15 characters")
    private String phone;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Size(max = 100, message = "Email cannot exceed 100 characters")
    private String email;

    @Size(max = 255, message = "Address cannot exceed 255 characters")
    private String address;

    @NotNull(message = "Join date is required")
    private LocalDate joinDate;

    @NotNull(message = "Customer status is required")
    private CustomerStatus status;

    @NotBlank(message = "Username is required")
    @Size(min = 4, max = 50, message = "Username must be between 4 and 50 characters")
    private String username;

    // Optional on update, required on create (validated manually in Service layer)
    @Size(min = 6, max = 255, message = "Password must be at least 6 characters")
    private String password;

    // ───────────────────────── Constructors ─────────────────────────

    public CustomerRequestDto() {
    }

    public CustomerRequestDto(String fullName, String phone, String email, String address, LocalDate joinDate, CustomerStatus status, String username, String password) {
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.joinDate = joinDate;
        this.status = status;
        this.username = username;
        this.password = password;
    }

    // ───────────────────────── Getters & Setters ─────────────────────────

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

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    // ───────────────────────── toString ─────────────────────────

    @Override
    public String toString() {
        return "CustomerRequestDto{" +
                "fullName='" + fullName + '\'' +
                ", phone='" + phone + '\'' +
                ", email='" + email + '\'' +
                ", address='" + address + '\'' +
                ", joinDate=" + joinDate +
                ", status=" + status +
                ", username='" + username + '\'' +
                '}';
    }
}
