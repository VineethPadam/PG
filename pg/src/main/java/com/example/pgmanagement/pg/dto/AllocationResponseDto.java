package com.example.pgmanagement.pg.dto;

import com.example.pgmanagement.pg.enums.AllocationStatus;

import java.time.LocalDate;

/**
 * DTO for sending Allocation details in API responses.
 */
public class AllocationResponseDto {

    private Long allocationId;
    private Long customerId;
    private String customerName;
    private Long roomId;
    private String roomNumber;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private Double agreedRent;
    private Double depositAmount;
    private AllocationStatus allocationStatus;

    // ───────────────────────── Constructors ─────────────────────────

    public AllocationResponseDto() {
    }

    public AllocationResponseDto(Long allocationId, Long customerId, String customerName, Long roomId, String roomNumber, LocalDate checkInDate, LocalDate checkOutDate, Double agreedRent, Double depositAmount, AllocationStatus allocationStatus) {
        this.allocationId = allocationId;
        this.customerId = customerId;
        this.customerName = customerName;
        this.roomId = roomId;
        this.roomNumber = roomNumber;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.agreedRent = agreedRent;
        this.depositAmount = depositAmount;
        this.allocationStatus = allocationStatus;
    }

    // ───────────────────────── Getters & Setters ─────────────────────────

    public Long getAllocationId() {
        return allocationId;
    }

    public void setAllocationId(Long allocationId) {
        this.allocationId = allocationId;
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

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public LocalDate getCheckInDate() {
        return checkInDate;
    }

    public void setCheckInDate(LocalDate checkInDate) {
        this.checkInDate = checkInDate;
    }

    public LocalDate getCheckOutDate() {
        return checkOutDate;
    }

    public void setCheckOutDate(LocalDate checkOutDate) {
        this.checkOutDate = checkOutDate;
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

    public AllocationStatus getAllocationStatus() {
        return allocationStatus;
    }

    public void setAllocationStatus(AllocationStatus allocationStatus) {
        this.allocationStatus = allocationStatus;
    }

    @Override
    public String toString() {
        return "AllocationResponseDto{" +
                "allocationId=" + allocationId +
                ", customerId=" + customerId +
                ", customerName='" + customerName + '\'' +
                ", roomId=" + roomId +
                ", roomNumber='" + roomNumber + '\'' +
                ", checkInDate=" + checkInDate +
                ", checkOutDate=" + checkOutDate +
                ", agreedRent=" + agreedRent +
                ", depositAmount=" + depositAmount +
                ", allocationStatus=" + allocationStatus +
                '}';
    }
}
