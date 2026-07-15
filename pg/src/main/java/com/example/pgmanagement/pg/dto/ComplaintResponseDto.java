package com.example.pgmanagement.pg.dto;

import com.example.pgmanagement.pg.enums.ComplaintStatus;

import java.time.LocalDate;

public class ComplaintResponseDto {

    private Long complaintId;
    private Long customerId;
    private String customerName;
    private String category;
    private String description;
    private LocalDate createdDate;
    private ComplaintStatus status;
    private String resolutionNotes;
    private LocalDate resolvedDate;

    // Constructors
    public ComplaintResponseDto() {
    }

    public ComplaintResponseDto(Long complaintId, Long customerId, String customerName, String category, String description, LocalDate createdDate, ComplaintStatus status, String resolutionNotes, LocalDate resolvedDate) {
        this.complaintId = complaintId;
        this.customerId = customerId;
        this.customerName = customerName;
        this.category = category;
        this.description = description;
        this.createdDate = createdDate;
        this.status = status;
        this.resolutionNotes = resolutionNotes;
        this.resolvedDate = resolvedDate;
    }

    // Getters & Setters
    public Long getComplaintId() {
        return complaintId;
    }

    public void setComplaintId(Long complaintId) {
        this.complaintId = complaintId;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDate createdDate) {
        this.createdDate = createdDate;
    }

    public ComplaintStatus getStatus() {
        return status;
    }

    public void setStatus(ComplaintStatus status) {
        this.status = status;
    }

    public String getResolutionNotes() {
        return resolutionNotes;
    }

    public void setResolutionNotes(String resolutionNotes) {
        this.resolutionNotes = resolutionNotes;
    }

    public LocalDate getResolvedDate() {
        return resolvedDate;
    }

    public void setResolvedDate(LocalDate resolvedDate) {
        this.resolvedDate = resolvedDate;
    }
}
