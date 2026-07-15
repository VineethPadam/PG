package com.example.pgmanagement.pg.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * DTO for creating a room allocation.
 */
public class AllocationRequestDto {

    @NotNull(message = "Customer ID is required")
    private Long customerId;

    @NotNull(message = "Room ID is required")
    private Long roomId;

    @NotNull(message = "Check-in date is required")
    private LocalDate checkInDate;

    @NotNull(message = "Agreed rent is required")
    @Min(value = 0, message = "Agreed rent cannot be negative")
    private Double agreedRent;

    @NotNull(message = "Deposit amount is required")
    @Min(value = 0, message = "Deposit amount cannot be negative")
    private Double depositAmount;

    // ───────────────────────── Constructors ─────────────────────────

    public AllocationRequestDto() {
    }

    public AllocationRequestDto(Long customerId, Long roomId, LocalDate checkInDate, Double agreedRent, Double depositAmount) {
        this.customerId = customerId;
        this.roomId = roomId;
        this.checkInDate = checkInDate;
        this.agreedRent = agreedRent;
        this.depositAmount = depositAmount;
    }

    // ───────────────────────── Getters & Setters ─────────────────────────

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }

    public LocalDate getCheckInDate() {
        return checkInDate;
    }

    public void setCheckInDate(LocalDate checkInDate) {
        this.checkInDate = checkInDate;
    }

    public Double getAgreedRent() {
        return agreedRent;
    }

    public void setAgreedRent(Double agreedRent) {
        this.agreedRent = agreedRent;
    }

    public Double getDepositAmount() {
        return depositAmount;
    }

    public void setDepositAmount(Double depositAmount) {
        this.depositAmount = depositAmount;
    }

    @Override
    public String toString() {
        return "AllocationRequestDto{" +
                "customerId=" + customerId +
                ", roomId=" + roomId +
                ", checkInDate=" + checkInDate +
                ", agreedRent=" + agreedRent +
                ", depositAmount=" + depositAmount +
                '}';
    }
}
